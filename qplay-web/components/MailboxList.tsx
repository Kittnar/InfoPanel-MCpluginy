"use client";

import { useState, useTransition } from "react";
import { markMessageReadAction } from "@/lib/actions/mailbox";
import { formatDateTime } from "@/lib/format";
import type { MailboxMessage } from "@/lib/types";

export default function MailboxList({ messages }: { messages: MailboxMessage[] }) {
  const [expandedId, setExpandedId] = useState<number | null>(null);
  const [, startTransition] = useTransition();

  function toggle(message: MailboxMessage) {
    const opening = expandedId !== message.id;
    setExpandedId(opening ? message.id : null);
    if (opening && !message.read) {
      startTransition(async () => {
        await markMessageReadAction(message.id);
      });
    }
  }

  return (
    <div className="flex flex-col divide-y divide-zinc-100">
      {messages.map((message) => {
        const isOpen = expandedId === message.id;
        return (
          <div key={message.id}>
            <button
              type="button"
              onClick={() => toggle(message)}
              className="flex w-full flex-col gap-0.5 px-1 py-2.5 text-left sm:flex-row sm:items-center sm:justify-between"
            >
              <span className={`text-sm ${message.read ? "text-zinc-700" : "font-semibold text-zinc-900"}`}>
                {!message.read && (
                  <span className="mr-2 inline-block h-2 w-2 rounded-full bg-qplay-red align-middle" />
                )}
                {message.subject}
                <span className="ml-2 text-xs font-normal text-zinc-400">od {message.senderNick}</span>
              </span>
              <span className="text-xs text-zinc-400">{formatDateTime(message.createdAt)}</span>
            </button>
            {isOpen && (
              <p className="whitespace-pre-wrap px-1 pb-3 text-sm text-zinc-600">{message.body}</p>
            )}
          </div>
        );
      })}
    </div>
  );
}
