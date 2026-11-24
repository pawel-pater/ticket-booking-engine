import { EventsList } from "@/features/events/components/EventsList";

export function HomePage() {
    return (
        <main className="max-w-6xl mx-auto px-4 py-8 space-y-6">
            <EventsList />
        </main>
    );
}
