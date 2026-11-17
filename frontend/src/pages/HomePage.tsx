import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { useAuthStore } from "@/features/auth/store/useAuthStore";
import { LogIn, LogOut, Ticket, User as UserIcon } from "lucide-react";
import { useNavigate } from "react-router-dom";

export function HomePage() {
    const { isAuthenticated, user, logout } = useAuthStore();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate("/login");
    };

    return (
        <div className="flex min-h-screen flex-col items-center justify-center bg-slate-50 p-8">
            <div className="mb-12 text-center">
                <div className="mb-6 flex justify-center">
                    <div className="rounded-2xl bg-indigo-100 p-4 shadow-inner ring-1 ring-indigo-200/50">
                        <Ticket className="h-10 w-10 text-indigo-600" />
                    </div>
                </div>
                <h1 className="mb-4 text-4xl font-bold tracking-tight text-slate-900 sm:text-5xl">
                    Ticket Reservation System
                </h1>
                <p className="text-lg text-slate-500">Powered by semantic search technology</p>
            </div>

            <Card className="w-full max-w-md shadow-lg border-t-4 border-t-indigo-600 border-slate-200">
                {isAuthenticated ? (
                    <>
                        <CardHeader className="text-center pb-4">
                            <CardTitle className="text-2xl">Welcome back!</CardTitle>
                            <CardDescription>You are securely authenticated.</CardDescription>
                        </CardHeader>
                        <CardContent className="flex flex-col items-center space-y-6">
                            <div className="flex w-full items-center justify-center space-x-3 rounded-lg bg-indigo-50/50 px-6 py-4 text-indigo-950 border border-indigo-100">
                                <UserIcon className="h-5 w-5 text-indigo-600" />
                                <span className="font-medium text-lg">
                                    {user?.firstName} {user?.lastName}
                                </span>
                            </div>
                            <Button
                                onClick={handleLogout}
                                variant="outline"
                                className="w-full h-11 text-slate-700 hover:text-slate-900 hover:bg-slate-100 border-slate-200"
                            >
                                <LogOut className="mr-2 h-4 w-4" />
                                Sign out
                            </Button>
                        </CardContent>
                    </>
                ) : (
                    <>
                        <CardHeader className="text-center pb-4">
                            <CardTitle className="text-2xl">Hello, Guest</CardTitle>
                            <CardDescription>
                                Please sign in to access the platform.
                            </CardDescription>
                        </CardHeader>
                        <CardContent className="flex flex-col items-center space-y-4">
                            <Button
                                onClick={() => navigate("/login")}
                                className="w-full h-11 bg-indigo-600 hover:bg-indigo-700 text-white shadow-sm transition-all"
                            >
                                <LogIn className="mr-2 h-4 w-4" />
                                Go to Sign In
                            </Button>
                        </CardContent>
                    </>
                )}
            </Card>
        </div>
    );
}
