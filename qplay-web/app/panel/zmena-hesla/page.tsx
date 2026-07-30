import Card from "@/components/Card";
import ChangePasswordForm from "@/components/ChangePasswordForm";

export const metadata = { title: "Změna hesla | QPlay" };

export default function ChangePasswordPage() {
  return (
    <div className="mx-auto max-w-lg">
      <Card title="Změna hesla">
        <ChangePasswordForm />
      </Card>
    </div>
  );
}
