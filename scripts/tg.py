#!/usr/bin/env python3
"""Мост к Telegram Bot API через GitHub Actions: getme, updates, send."""
import json
import os
import sys
import urllib.error
import urllib.parse
import urllib.request

TOKEN = os.environ["TG"]
API = f"https://api.telegram.org/bot{TOKEN}/"


def call(method, **params):
    data = urllib.parse.urlencode(params).encode() if params else None
    req = urllib.request.Request(API + method, data=data)
    try:
        with urllib.request.urlopen(req, timeout=30) as r:
            return json.load(r)
    except urllib.error.HTTPError as e:
        return json.load(e)


def main():
    act = os.environ.get("ACT", "getme")
    if act == "getme":
        r = call("getMe")
        print("ok:", r.get("ok"), r.get("description", ""))
        u = r.get("result") or {}
        for k in ("id", "is_bot", "first_name", "username"):
            print(f"{k}: {u.get(k)}")
    elif act == "updates":
        r = call("getUpdates")
        print("ok:", r.get("ok"), r.get("description", ""))
        for upd in r.get("result") or []:
            msg = upd.get("message") or upd.get("channel_post") or {}
            chat = msg.get("chat") or {}
            print(json.dumps({
                "update_id": upd.get("update_id"),
                "chat_id": chat.get("id"),
                "type": chat.get("type"),
                "name": chat.get("title") or chat.get("username") or chat.get("first_name"),
                "text": msg.get("text"),
            }, ensure_ascii=False))
    elif act == "send":
        r = call("sendMessage", chat_id=os.environ["CHAT"], text=os.environ["TEXT"])
        print("ok:", r.get("ok"), r.get("description", ""))
    else:
        print("неизвестное действие:", act, file=sys.stderr)
        sys.exit(2)


if __name__ == "__main__":
    main()
