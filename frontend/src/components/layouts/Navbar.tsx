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

    return (
        <header className="h-16 bg-white border-b border-slate-200 px-4 flex items-center justify-between sticky top-0 z-10">
            <div className="flex items-center gap-4">
                <h1
                    onClick={() => navigate("/")}
                    className="text-xl font-bold text-indigo-600 cursor-pointer hover:opacity-80 transition-opacity"
                >
                    Ticket Reservation System
                </h1>
            </div>

            <div className="flex items-center gap-4">
                <DropdownMenu>
                    <DropdownMenuTrigger
                        className={`inline-flex items-center justify-center whitespace-nowrap text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-indigo-500 disabled:pointer-events-none disabled:opacity-50 h-10 w-10 rounded-full border border-slate-300 cursor-pointer ${
                            isAuthenticated
                                ? "bg-indigo-50 text-indigo-600 border-indigo-200"
                                : "bg-white text-slate-600 hover:bg-slate-100 hover:text-slate-900"
                        }`}
                    >
                        <User className="h-5 w-5" />
                    </DropdownMenuTrigger>

                    <DropdownMenuContent
                        align="end"
                        className="w-56 mt-1 rounded-xl shadow-lg border-slate-200"
                    >
                        {isAuthenticated ? (
                            <>
                                <DropdownMenuGroup>
                                    <DropdownMenuLabel className="flex flex-col p-2">
                                        <span className="text-base font-semibold text-slate-900 tracking-tight">
                                            {user?.firstName} {user?.lastName}
                                        </span>
                                        <span className="text-xs font-normal text-slate-500 mt-0.5">
                                            {user?.email}
                                        </span>
                                    </DropdownMenuLabel>
                                    <DropdownMenuSeparator />

                                    <DropdownMenuItem
                                        onClick={() => navigate("/reservations")}
                                        className="cursor-pointer text-slate-600 data-[highlighted]:bg-slate-50 data-[highlighted]:text-slate-900 focus:bg-slate-50"
                                    >
                                        <CalendarRange className="mr-2 h-4 w-4" />
                                        <span>Reservations</span>
                                    </DropdownMenuItem>

                                    <DropdownMenuItem
                                        onClick={() => navigate("/settings")}
                                        className="cursor-pointer text-slate-600 data-[highlighted]:bg-slate-50 data-[highlighted]:text-slate-900 focus:bg-slate-50"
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
                                        className={`cursor-pointer text-red-600 data-[highlighted]:bg-red-50 data-[highlighted]:text-red-700 focus:bg-red-50 ${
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
                                    className="cursor-pointer text-indigo-600 focus:text-indigo-700 focus:bg-indigo-50 font-medium"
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
