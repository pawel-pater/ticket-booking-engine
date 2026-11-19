import { EventList } from "@/features/events/components/EventList";

export function HomePage() {
    return (
        <main className="max-w-6xl mx-auto px-4 py-8 space-y-6">
            <EventList />
        </main>
    );
}
