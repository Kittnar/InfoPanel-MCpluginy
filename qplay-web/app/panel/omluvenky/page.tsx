import Card from "@/components/Card";
import ExcuseForm from "@/components/ExcuseForm";
import ExcuseReviewQueue from "@/components/ExcuseReviewQueue";
import { requireRole } from "@/lib/auth-guard";
import { apiFetch } from "@/lib/api";
import { formatDate } from "@/lib/format";
import { hasRole, rolesForGroup } from "@/lib/roles";
import type { StaffExcuse } from "@/lib/types";

export const metadata = { title: "Omluvenky | QPlay" };

export default async function OmluvenkyPage() {
  // Omluvenky vyplňuje jen staff - hráče bez role MODERATOR requireRole
  // rovnou přesměruje zpátky na Domů, položka v menu je pro ně bez efektu.
  const profile = await requireRole("MODERATOR");
  const isAdmin = hasRole(rolesForGroup(profile.groupName), "ADMIN");

  const [mine, all] = await Promise.all([
    apiFetch<StaffExcuse[]>("/api/excuses/mine"),
    isAdmin ? apiFetch<StaffExcuse[]>("/api/excuses/all") : Promise.resolve<StaffExcuse[]>([]),
  ]);

  return (
    <div className="mx-auto flex max-w-2xl flex-col gap-5">
      <Card title="Nahlásit omluvenku">
        <ExcuseForm />
      </Card>

      <Card title="Moje omluvenky">
        {mine.length === 0 ? (
          <p className="py-4 text-center text-sm text-zinc-500">Zatím jsi nenahlásil žádnou omluvenku.</p>
        ) : (
          <div className="flex flex-col divide-y divide-zinc-100">
            {mine.map((excuse) => (
              <div key={excuse.id} className="flex flex-col gap-1 py-3 text-sm">
                <div className="flex items-center justify-between">
                  <span className="font-medium text-zinc-900">
                    {formatDate(excuse.dateFrom)} – {formatDate(excuse.dateTo)}
                  </span>
                  <span
                    className={`rounded-md px-2.5 py-1 text-xs font-semibold text-white ${
                      excuse.acknowledged ? "bg-ok" : "bg-zinc-400"
                    }`}
                  >
                    {excuse.acknowledged ? "Potvrzeno" : "Čeká na potvrzení"}
                  </span>
                </div>
                <p className="text-zinc-500">{excuse.reason}</p>
              </div>
            ))}
          </div>
        )}
      </Card>

      {isAdmin && (
        <Card title="Fronta ke schválení">
          {all.length === 0 ? (
            <p className="py-4 text-center text-sm text-zinc-500">Žádné nevyřízené omluvenky.</p>
          ) : (
            <ExcuseReviewQueue excuses={all} />
          )}
        </Card>
      )}
    </div>
  );
}
