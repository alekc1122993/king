#!/usr/bin/env python3
"""Проверяет новые письма на kingbrowserapp@gmail.com и шлёт их в Telegram.

Состояние (последний UID) лежит в .state/mail.json и переносится кэшем Actions.
"""
import email
import imaplib
import json
import os
import ssl
import sys
import urllib.error
import urllib.parse
import urllib.request
from email.header import decode_header, make_header

TOKEN = os.environ["TG"]
CHAT = os.environ["CHAT"]
PASSWORD = os.environ["GMAIL_PASS"]
ADDRESS = "kingbrowserapp@gmail.com"
STATE_DIR = ".state"
STATE = os.path.join(STATE_DIR, "mail.json")
API = f"https://api.telegram.org/bot{TOKEN}/sendMessage"


def tg(text):
    data = urllib.parse.urlencode({"chat_id": CHAT, "text": text, "disable_web_page_preview": "true"}).encode()
    req = urllib.request.Request(API, data=data)
    try:
        with urllib.request.urlopen(req, timeout=30) as r:
            return json.load(r).get("ok", False)
    except urllib.error.HTTPError as e:
        print("telegram:", e.read().decode(errors="replace")[:300])
        return False


def load():
    try:
        with open(STATE, "r", encoding="utf-8") as f:
            return json.load(f)
    except (FileNotFoundError, json.JSONDecodeError):
        return {}


def save(state):
    os.makedirs(STATE_DIR, exist_ok=True)
    with open(STATE, "w", encoding="utf-8") as f:
        json.dump(state, f)


def header(msg, name):
    value = msg.get(name, "")
    return str(make_header(decode_header(value))).strip()


def main():
    state = load()
    last = int(state.get("last_uid", 0))

    ctx = ssl.create_default_context()
    with imaplib.IMAP4_SSL("imap.gmail.com", 993, ssl_context=ctx, timeout=30) as m:
        m.login(ADDRESS, PASSWORD)
        m.select("INBOX", readonly=True)
        typ, data = m.uid("search", None, "ALL")
        uids = [int(x) for x in (data[0] or b"").split()]
        newest = max(uids) if uids else 0

        if not state:
            save({"last_uid": newest})
            tg(f"Мониторинг почты включён.\n{ADDRESS}\nПисем сейчас: {len(uids)}.")
            print("первый запуск, состояние:", newest)
            return

        new = [u for u in uids if u > last]
        if not new:
            print("новых писем нет, последний UID:", last)
            return

        sent = 0
        for uid in new[-5:]:
            typ, d = m.uid("fetch", str(uid), "(BODY.PEEK[HEADER.FIELDS (FROM SUBJECT DATE)])")
            if typ != "OK" or not d or not d[0]:
                continue
            msg = email.message_from_bytes(d[0][1])
            text = f"Новое письмо\n\nОт: {header(msg, 'From')}\nТема: {header(msg, 'Subject')}"
            if tg(text):
                sent += 1
        if len(new) > 5:
            tg(f"И ещё писем: {len(new) - 5}.")
        save({"last_uid": newest})
        print("новых:", len(new), "отправлено:", sent)


if __name__ == "__main__":
    main()
