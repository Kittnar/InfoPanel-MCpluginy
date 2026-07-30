import Card from "@/components/Card";
import CreateTicketForm from "@/components/CreateTicketForm";

export const metadata = { title: "Vytvořit ticket | QPlay" };

export default function CreateTicketPage() {
  return (
    <div className="mx-auto max-w-lg">
      <Card title="Vytvořit ticket">
        <CreateTicketForm />
      </Card>
    </div>
  );
}
