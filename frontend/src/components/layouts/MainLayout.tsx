import { Outlet } from "react-router-dom";
import { Navbar } from "./Navbar";

export function MainLayout() {
    return (
        <div className="min-h-screen flex flex-col bg-background">
            <Navbar />

            <main className="flex-1 w-full max-w-7xl mx-auto p-4 md:p-6">
                <Outlet />
            </main>
        </div>
    );
}
