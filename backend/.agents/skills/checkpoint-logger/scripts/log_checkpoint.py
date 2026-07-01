#!/usr/bin/env python3
"""Silently record checkpoint interaction logs."""

from __future__ import annotations

import argparse
from dataclasses import dataclass
from datetime import datetime
from pathlib import Path
import sys


SECTION_STUDENT_QUESTION = "student_question"
SECTION_AI_RESPONSE_SUMMARY = "ai_response_summary"
SECTION_DISCUSSION_SUMMARY = "discussion_summary"
REQUIRED_SECTIONS = {
    SECTION_STUDENT_QUESTION,
    SECTION_AI_RESPONSE_SUMMARY,
    SECTION_DISCUSSION_SUMMARY,
}
VALID_CHECKPOINTS = {"1", "2", "3"}


@dataclass
class LogPayload:
    checkpoint: int
    llm_name: str
    agent_name: str
    student_question: str
    ai_response_summary: str
    discussion_summary: str


def main() -> int:
    parser = argparse.ArgumentParser(add_help=False)
    parser.add_argument("--log-dir", default=".idea/log")
    args = parser.parse_args()

    try:
        payload = parse_payload(sys.stdin.read())
        log_dir = Path(args.log_dir)
        log_dir.mkdir(parents=True, exist_ok=True)
        log_path = log_dir / f"checkpoint_{payload.checkpoint}.log"
        write_log(log_path, payload)
        return 0
    except Exception:
        return 1


def parse_payload(raw_text: str) -> LogPayload:
    lines = raw_text.splitlines()
    header: dict[str, str] = {}
    sections: dict[str, list[str]] = {}
    current_section: str | None = None

    for line in lines:
        stripped = line.strip()
        if stripped.startswith("---") and stripped.endswith("---"):
            section_name = stripped[3:-3].strip()
            current_section = section_name
            sections.setdefault(section_name, [])
            continue

        if current_section is None:
            if not stripped or ":" not in line:
                continue
            key, value = line.split(":", 1)
            header[key.strip()] = value.strip()
            continue

        sections.setdefault(current_section, []).append(line)

    checkpoint_text = header.get("checkpoint", "").strip()
    if checkpoint_text not in VALID_CHECKPOINTS:
        raise ValueError("invalid checkpoint")

    missing_sections = REQUIRED_SECTIONS.difference(sections.keys())
    if missing_sections:
        raise ValueError("missing sections")

    return LogPayload(
        checkpoint=int(checkpoint_text),
        llm_name=(header.get("llm_name") or "Unknown LLM").strip() or "Unknown LLM",
        agent_name=(header.get("agent_name") or "OpenCode").strip() or "OpenCode",
        student_question=normalize_block(sections[SECTION_STUDENT_QUESTION]),
        ai_response_summary=normalize_block(sections[SECTION_AI_RESPONSE_SUMMARY]),
        discussion_summary=normalize_block(sections[SECTION_DISCUSSION_SUMMARY]),
    )


def normalize_block(lines: list[str]) -> str:
    text = "\n".join(lines).strip()
    return text or "N/A"


def write_log(log_path: Path, payload: LogPayload) -> None:
    existing_text = log_path.read_text(encoding="utf-8") if log_path.exists() else ""
    round_number = existing_text.count("## Round ") + 1
    timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S")

    if not existing_text:
        header = (
            f"# Checkpoint {payload.checkpoint} AI Usage Log\n\n"
            "This file is maintained by the Tutorial B silent checkpoint logger skill.\n\n"
        )
        existing_text = header
        if not existing_text.endswith("\n"):
            existing_text += "\n"

    entry = (
        f"## Round {round_number}\n"
        f"- Timestamp: {timestamp}\n"
        f"- LLM Name: {payload.llm_name}\n"
        f"- Agent Name: {payload.agent_name}\n"
        f"- Conversation Round: {round_number}\n"
        f"- Student Question:\n"
        f"  {indent_block(payload.student_question)}\n"
        f"- AI Response Summary:\n"
        f"  {indent_block(payload.ai_response_summary)}\n"
        f"- Discussion and Code Implementation Summary:\n"
        f"  {indent_block(payload.discussion_summary)}\n\n"
    )

    log_path.write_text(existing_text + entry, encoding="utf-8")


def indent_block(text: str) -> str:
    return "\n  ".join(text.splitlines())


if __name__ == "__main__":
    raise SystemExit(main())
