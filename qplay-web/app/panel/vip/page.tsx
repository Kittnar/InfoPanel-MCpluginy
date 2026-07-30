import Card from "@/components/Card";
import ActivateVipForm from "@/components/ActivateVipForm";

export const metadata = { title: "Aktivovat VIP kód | QPlay" };

export default function ActivateVipPage() {
  return (
    <div className="mx-auto max-w-lg">
      <Card title="Aktivovat VIP kód">
        <ActivateVipForm />
      </Card>
    </div>
  );
}
