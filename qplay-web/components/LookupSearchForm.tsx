export default function LookupSearchForm({ initialQuery }: { initialQuery: string }) {
  return (
    <form action="/panel/admin/lookup" method="GET" className="flex gap-2">
      <input
        type="text"
        name="query"
        defaultValue={initialQuery}
        placeholder="Nick nebo UUID hráče"
        className="flex-1 rounded-lg border border-zinc-300 px-3.5 py-2.5 text-sm outline-none focus:border-qplay-red focus:ring-1 focus:ring-qplay-red"
      />
      <button
        type="submit"
        className="rounded-lg bg-qplay-red px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-qplay-red-dark"
      >
        Hledat
      </button>
    </form>
  );
}
