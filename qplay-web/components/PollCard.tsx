"use client";

import { useState, useTransition } from "react";
import { voteAction } from "@/lib/actions/poll";
import type { Poll } from "@/lib/types";

export default function PollCard({ poll }: { poll: Poll }) {
  const [error, setError] = useState<string | null>(null);
  const [votingOptionId, setVotingOptionId] = useState<number | null>(null);
  const [pending, startTransition] = useTransition();

  const showResults = poll.voted || !poll.votingOpen;

  function vote(optionId: number) {
    setError(null);
    setVotingOptionId(optionId);
    startTransition(async () => {
      const result = await voteAction(poll.id, optionId);
      if (result.error) {
        setError(result.error);
      }
      setVotingOptionId(null);
    });
  }

  return (
    <div className="flex flex-col gap-3">
      <h3 className="text-base font-semibold text-zinc-900">{poll.question}</h3>

      {!poll.votingOpen && (
        <p className="text-xs font-medium text-zinc-500">Hlasování v této anketě je uzavřené.</p>
      )}

      <div className="flex flex-col gap-2.5">
        {poll.options.map((option) => (
          <div key={option.id}>
            {showResults ? (
              <div className="flex flex-col gap-1">
                <div className="flex items-center justify-between text-sm">
                  <span
                    className={
                      option.id === poll.votedOptionId
                        ? "font-semibold text-qplay-red"
                        : "text-zinc-700"
                    }
                  >
                    {option.label}
                    {option.id === poll.votedOptionId ? " (tvá volba)" : ""}
                  </span>
                  <span className="text-zinc-500">
                    {option.votes}x &middot; {option.percentage.toFixed(1)}%
                  </span>
                </div>
                <div className="h-2.5 w-full overflow-hidden rounded-full bg-zinc-100">
                  <div
                    className="h-full rounded-full bg-qplay-red transition-all"
                    style={{ width: `${option.percentage}%` }}
                  />
                </div>
              </div>
            ) : (
              <button
                type="button"
                onClick={() => vote(option.id)}
                disabled={pending}
                className="w-full rounded-lg border border-zinc-300 px-3.5 py-2.5 text-left text-sm font-medium text-zinc-700 transition-colors hover:border-qplay-red hover:bg-red-50/40 disabled:opacity-60"
              >
                {pending && votingOptionId === option.id ? "Odesílám…" : option.label}
              </button>
            )}
          </div>
        ))}
      </div>

      <p className="text-xs text-zinc-400">Celkem hlasů: {poll.totalVotes}</p>

      {error && <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">{error}</p>}
    </div>
  );
}
