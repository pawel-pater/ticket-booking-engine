import { useLogout } from "@/features/auth/hooks/useLogout";
import { useAuthStore } from "@/features/auth/store/useAuthStore";
import { CalendarRange, Loader2, LogIn, LogOut, Settings, User } from "lucide-react";
import { useNavigate } from "react-router-dom";
import {
    DropdownMenu,
    DropdownMenuContent,
    DropdownMenuGroup,
    DropdownMenuItem,
    DropdownMenuLabel,
    DropdownMenuSeparator,
    DropdownMenuTrigger,
} from "../ui/dropdown-menu";

export function Navbar() {
    const isAuthenticated = useAuthStore((state) => state.isAuthenticated);
    const user = useAuthStore((state) => state.user);
    const navigate = useNavigate();
    const { logout, isLoading } = useLogout();
    const canManageEvents = user?.role === "ADMIN" || user?.role === "EDITOR";

    return (
        <header className="sticky top-0 z-10 flex h-16 items-center justify-between border-b border-border bg-card/95 px-4 backdrop-blur">
            <div className="flex items-center gap-4">
                <h1
                    onClick={() => navigate("/")}
                    className="cursor-pointer text-xl font-bold text-primary transition-colors hover:text-accent"
                >
                    Ticket Reservation System
                </h1>
            </div>

            <div className="flex items-center gap-4">
                <DropdownMenu>
                    <DropdownMenuTrigger
                        className={`inline-flex h-10 w-10 cursor-pointer items-center justify-center rounded-full border text-sm font-medium whitespace-nowrap transition-colors focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none disabled:pointer-events-none disabled:opacity-50 ${
                            isAuthenticated
                                ? "border-accent/50 bg-primary text-accent"
                                : "border-border bg-background text-muted-foreground hover:bg-muted hover:text-foreground"
                        }`}
                    >
                        <User className="h-5 w-5" />
                    </DropdownMenuTrigger>

                    <DropdownMenuContent
                        align="end"
                        className="w-56 mt-1 rounded-xl shadow-lg border-border"
                    >
                        {isAuthenticated ? (
                            <>
                                <DropdownMenuGroup>
                                    <DropdownMenuLabel className="flex flex-col p-2">
                                        <span className="text-base font-semibold tracking-tight text-card-foreground">
                                            {user?.firstName} {user?.lastName}
                                        </span>
                                        <span className="text-xs font-normal text-muted-foreground mt-0.5">
                                            {user?.email}
                                            <br />
                                            {user?.role && `(${user.role.toLocaleLowerCase()})`}
                                        </span>
                                    </DropdownMenuLabel>
                                    <DropdownMenuSeparator />

                                    {canManageEvents && (
                                        <DropdownMenuItem
                                            onClick={() => navigate("/admin/events")}
                                            className="cursor-pointer text-foreground data-[highlighted]:bg-muted data-[highlighted]:text-foreground focus:bg-muted"
                                        >
                                            <CalendarRange className="mr-2 h-4 w-4" />
                                            <span>Events</span>
                                        </DropdownMenuItem>
                                    )}

                                    <DropdownMenuItem
                                        onClick={() => navigate("/reservations")}
                                        className="cursor-pointer text-foreground data-[highlighted]:bg-muted data-[highlighted]:text-foreground focus:bg-muted"
                                    >
                                        <CalendarRange className="mr-2 h-4 w-4" />
                                        <span>Reservations</span>
                                    </DropdownMenuItem>

                                    <DropdownMenuItem
                                        onClick={() => navigate("/settings")}
                                        className="cursor-pointer text-foreground data-[highlighted]:bg-muted data-[highlighted]:text-foreground focus:bg-muted"
                                    >
                                        <Settings className="mr-2 h-4 w-4" />
                                        <span>Settings</span>
                                    </DropdownMenuItem>

                                    <DropdownMenuSeparator />

                                    <DropdownMenuItem
                                        disabled={isLoading}
                                        onClick={(e) => {
                                            e.preventDefault();
                                            if (!isLoading) {
                                                logout();
                                            }
                                        }}
                                        className={`cursor-pointer text-destructive data-[highlighted]:bg-destructive/10 data-[highlighted]:text-destructive focus:bg-destructive/10 ${
                                            isLoading ? "opacity-70 pointer-events-none" : ""
                                        }`}
                                    >
                                        {isLoading ? (
                                            <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                                        ) : (
                                            <LogOut className="mr-2 h-4 w-4" />
                                        )}
                                        <span>{isLoading ? "Logging out..." : "Log out"}</span>
                                    </DropdownMenuItem>
                                </DropdownMenuGroup>
                            </>
                        ) : (
                            <>
                                <DropdownMenuItem
                                    onClick={() => navigate("/login")}
                                    className="cursor-pointer font-medium text-primary focus:bg-primary/10 focus:text-primary"
                                >
                                    <LogIn className="mr-2 h-4 w-4" />
                                    <span>Sign In</span>
                                </DropdownMenuItem>
                            </>
                        )}
                    </DropdownMenuContent>
                </DropdownMenu>
            </div>
        </header>
    );
}
