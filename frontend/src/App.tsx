import { Toaster } from "@/components/ui/sonner";
import { Loader2, Ticket } from "lucide-react";
import { useEffect, useState } from "react";
import { BrowserRouter, Route, Routes } from "react-router-dom";
import "./App.css";
import { MainLayout } from "./components/layouts/MainLayout";
import { LoginPage } from "./features/auth/pages/LoginPage";
import { useAuthStore } from "./features/auth/store/useAuthStore";
import { AdminEventsPage } from "./features/events/pages/AdminEventPage";
import { usersApi } from "./features/users/api/usersApi";
import { RegisterPage } from "./features/users/pages/RegisterPage";
import { SettingsPage } from "./features/users/pages/SettingsPage";
import { HomePage } from "./pages/HomePage";

function App() {
    const { setUser, logout } = useAuthStore();
    const [isChecking, setIsChecking] = useState(true);

    useEffect(() => {
        const checkSession = async () => {
            try {
                const user = await usersApi.getMe();
                setUser(user);
            } catch (error) {
                logout();
            } finally {
                setIsChecking(false);
            }
        };
        checkSession();
    }, [setUser, logout]);

    if (isChecking) {
        return (
            <div className="flex min-h-screen flex-col items-center justify-center bg-background p-4">
                <div className="flex flex-col items-center space-y-6">
                    <div className="flex h-20 w-20 items-center justify-center rounded-2xl bg-primary shadow-lg ring-1 ring-primary/20 animate-pulse">
                        <Ticket className="h-10 w-10 text-accent" />
                    </div>
                    <div className="flex items-center space-x-3 text-muted-foreground">
                        <Loader2 className="h-5 w-5 animate-spin text-primary" />
                        <p className="text-lg font-medium tracking-tight">
                            Initializing session...
                        </p>
                    </div>
                </div>
            </div>
        );
    }

    return (
        <BrowserRouter>
            <Routes>
                <Route path="/login" element={<LoginPage />} />
                <Route path="/register" element={<RegisterPage />} />
                <Route element={<MainLayout />}>
                    <Route path="/" element={<HomePage />} />
                    <Route path="/settings" element={<SettingsPage />} />
                    <Route path="/admin/events" element={<AdminEventsPage />} />
                </Route>
            </Routes>
            <Toaster position="bottom-right" />
        </BrowserRouter>
    );
}

export default App;
