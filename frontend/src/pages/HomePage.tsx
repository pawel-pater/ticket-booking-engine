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
        <div className="flex min-h-screen flex-col items-center justify-center bg-background p-8">
            <div className="mb-12 text-center">
                <div className="mb-6 flex justify-center">
                    <div className="rounded-2xl bg-primary p-4 shadow-lg ring-1 ring-primary/20">
                        <Ticket className="h-10 w-10 text-accent" />
                    </div>
                </div>
                <h1 className="mb-4 text-4xl font-bold tracking-tight text-foreground sm:text-5xl">
                    Ticket Reservation System
                </h1>
                <p className="text-lg text-muted-foreground">Powered by semantic search technology</p>
            </div>

            <Card className="w-full max-w-md border-t-4 border-t-accent border-border shadow-lg">
                {isAuthenticated ? (
                    <>
                        <CardHeader className="text-center pb-4">
                            <CardTitle className="text-2xl">Welcome back!</CardTitle>
                            <CardDescription>You are securely authenticated.</CardDescription>
                        </CardHeader>
                        <CardContent className="flex flex-col items-center space-y-6">
                            <div className="flex w-full items-center justify-center space-x-3 rounded-lg border border-accent/30 bg-accent/10 px-6 py-4 text-accent-foreground">
                                <UserIcon className="h-5 w-5 text-accent-foreground" />
                                <span className="font-medium text-lg">
                                    {user?.firstName} {user?.lastName}
                                </span>
                            </div>
                            <Button
                                onClick={handleLogout}
                                variant="outline"
                                className="h-11 w-full border-border text-foreground hover:bg-muted"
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
                                className="h-11 w-full bg-primary text-primary-foreground shadow-sm transition-all hover:bg-primary/90"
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
