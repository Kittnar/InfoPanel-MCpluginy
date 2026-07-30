import LoginForm from "@/components/LoginForm";

export const metadata = {
  title: "Přihlášení | QPlay",
};

export default function LoginPage() {
  return (
    <div className="flex min-h-screen items-center justify-center bg-topbar px-4">
      <div className="w-full max-w-sm">
        <div className="mb-8 text-center">
          <span className="text-3xl font-black tracking-tight text-qplay-red">QPlay</span>
          <p className="mt-1 text-sm text-zinc-400">Přihlas se do svého hráčského panelu</p>
        </div>

        <div className="rounded-2xl border border-zinc-800 bg-sidebar p-8 shadow-xl">
          <LoginForm />
        </div>

        <p className="mt-6 text-center text-xs text-zinc-500">
          Problém s přihlášením? Vytvoř si ticket v podpoře přímo na serveru.
        </p>
      </div>
    </div>
  );
}
