"""Run with Python 3.10+, yt-dlp and FFmpeg installed on this computer."""
import argparse
import json
import re
import secrets
import shutil
import subprocess
import threading
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlsplit

DOMAINS = ("douyin.com", "iqiyi.com", "iq.com", "youtube.com", "youtu.be")
SLOTS = threading.BoundedSemaphore(2)


def supported(url):
    try:
        uri = urlsplit(url)
        return (uri.scheme == "https" and uri.username is None and uri.port in (None, 443)
                and any(uri.hostname == d or (uri.hostname or "").endswith("." + d) for d in DOMAINS))
    except ValueError:
        return False


def extract_info(url, extractor, *, for_playback):
    options = ["-f", "bv*[vcodec^=avc1][height<=720]+ba[acodec^=mp4a]/b[height<=720]/b"] if for_playback else []
    result = subprocess.run(
        [extractor, "--ignore-config", "--no-playlist", "--no-warnings", "--socket-timeout", "12",
         *options, "-J", "--", url], stdout=subprocess.PIPE, stderr=subprocess.PIPE, timeout=45, check=True)
    return json.loads(result.stdout)


def media_command(info):
    formats = info.get("requested_formats") or [info]
    command = ["ffmpeg", "-nostdin", "-hide_banner", "-loglevel", "error"]
    for media in formats:
        target = media["url"]
        if urlsplit(target).scheme not in ("http", "https"):
            raise ValueError("Unsupported media transport")
        headers = {**info.get("http_headers", {}), **media.get("http_headers", {})}
        lines = [f"{key}: {value}\r\n" for key, value in headers.items()
                 if re.fullmatch(r"[\w-]+", key) and "\r" not in value and "\n" not in value]
        command += ["-rw_timeout", "15000000"]
        if lines:
            command += ["-headers", "".join(lines)]
        command += ["-i", target]
    return command + ["-map", "0:v:0", "-map", f"{len(formats) - 1}:a:0?",
                      "-c:v", "copy", "-c:a", "aac", "-f", "mpegts", "pipe:1"]


def main():
    args = argparse.ArgumentParser()
    args.add_argument("--bind", required=True, help="Computer LAN IPv4 address")
    args.add_argument("--port", type=int, default=8765)
    config = args.parse_args()
    extractor = shutil.which("yt-dlp")
    if not extractor or not shutil.which("ffmpeg"):
        args.error("Install yt-dlp and FFmpeg and add them to PATH.")
    prefix = "/" + secrets.token_hex(16)
    path = prefix + "/stream"
    metadata_path = prefix + "/metadata"

    class Handler(BaseHTTPRequestHandler):
        def log_message(self, *_):
            pass  # Keep the access token and signed media URLs out of access logs.

        def do_GET(self):
            self.connection.settimeout(30)
            request = urlsplit(self.path)
            metadata = secrets.compare_digest(request.path.encode(), metadata_path.encode())
            if not metadata and not secrets.compare_digest(request.path.encode(), path.encode()):
                self.send_error(404)
                return
            query = parse_qs(request.query)
            url = query.get("url", [""])[0]
            if not supported(url):
                self.send_error(400, "Unsupported share URL")
                return
            if not SLOTS.acquire(blocking=False):
                self.send_error(503, "Resolver busy")
                return
            try:
                try:
                    info = extract_info(url, extractor, for_playback=not metadata)
                    if metadata:
                        title = info.get("title")
                        if not isinstance(title, str) or not title.strip():
                            self.send_error(502, "Video title unavailable")
                            return
                        body = json.dumps({"title": title.strip()}).encode("utf-8")
                        self.send_response(200)
                        self.send_header("Content-Type", "application/json; charset=utf-8")
                        self.send_header("Content-Length", str(len(body)))
                        self.end_headers()
                        self.wfile.write(body)
                        return
                    command = media_command(info)
                    process = subprocess.Popen(command, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL)
                except (OSError, ValueError, KeyError, subprocess.SubprocessError):
                    print("Share link extraction failed. Check site access and yt-dlp.", flush=True)
                    self.send_error(502, "Share link extraction failed")
                    return
                try:
                    first = process.stdout.read1(64 * 1024)
                    if not first:
                        print("FFmpeg could not open the resolved media.", flush=True)
                        self.send_error(502, "No playable media")
                        return
                    self.send_response(200)
                    self.send_header("Content-Type", "video/mp2t")
                    self.send_header("Connection", "close")
                    self.end_headers()
                    self.wfile.write(first)
                    while data := process.stdout.read1(64 * 1024):
                        self.wfile.write(data)
                except OSError:
                    pass
                finally:
                    process.kill()
                    process.wait()
                    process.stdout.close()
            finally:
                SLOTS.release()

    with ThreadingHTTPServer((config.bind, config.port), Handler) as server:
        print(f"http://{config.bind}:{config.port}{path}", flush=True)
        server.serve_forever()


if __name__ == "__main__":
    main()
