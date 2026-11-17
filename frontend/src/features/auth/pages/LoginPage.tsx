import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { zodResolver } from "@hookform/resolvers/zod";
import { Loader2, LockKeyhole } from "lucide-react";
import { useForm } from "react-hook-form";
import { useNavigate } from "react-router-dom";
import * as z from "zod";
import { useLogin } from "../hooks/useLogin";

const loginSchema = z.object({
    email: z.email({ message: "Invalid email address" }),
    password: z
        .string()
        .min(8, { message: "Password must be between 8 and 64 characters" })
        .max(64, { message: "Password must be between 8 and 64 characters" })
        .regex(/^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d@$!%*#?&]+$/, {
            message: "Password must contain at least one letter and one number",
        }),
});

type LoginFormValues = z.infer<typeof loginSchema>;

export function LoginPage() {
    const { login, apiError, isLoading } = useLogin();
    const navigate = useNavigate();

    const handleClickRegister = () => {
        navigate("/register");
    };

    const {
        register,
        handleSubmit,
        formState: { errors },
    } = useForm<LoginFormValues>({
        resolver: zodResolver(loginSchema),
    });

    return (
        <div className="flex min-h-screen w-full items-center justify-center bg-slate-50 p-4">
            <Card className="w-full max-w-[420px] shadow-lg border-t-4 border-t-indigo-600 border-slate-200">
                <CardHeader className="space-y-2 text-center pb-6">
                    <div className="mx-auto mb-2 flex h-12 w-12 items-center justify-center rounded-2xl bg-indigo-100 shadow-inner ring-1 ring-indigo-200/50">
                        <LockKeyhole className="h-6 w-6 text-indigo-600" />
                    </div>
                    <CardTitle className="text-2xl font-bold tracking-tight text-slate-900">
                        Sign In
                    </CardTitle>
                    <CardDescription className="text-base text-slate-500">
                        Enter your credentials to access the platform
                    </CardDescription>
                </CardHeader>
                <CardContent>
                    <form onSubmit={handleSubmit(login)} className="space-y-5">
                        <div className="space-y-2 text-left">
                            <Label htmlFor="email" className="text-slate-700">
                                Email
                            </Label>
                            <Input
                                id="email"
                                type="email"
                                placeholder="john.doe@example.com"
                                className="h-11 border-slate-300 focus-visible:ring-indigo-600"
                                {...register("email")}
                            />
                            {errors.email && (
                                <p className="text-sm font-medium text-red-500">
                                    {errors.email.message}
                                </p>
                            )}
                        </div>

                        <div className="space-y-2 text-left">
                            <Label htmlFor="password" className="text-slate-700">
                                Password
                            </Label>
                            <Input
                                id="password"
                                type="password"
                                className="h-11 border-slate-300 focus-visible:ring-indigo-600"
                                placeholder="••••••••"
                                {...register("password")}
                            />
                            {errors.password && (
                                <p className="text-sm font-medium text-red-500">
                                    {errors.password.message}
                                </p>
                            )}
                        </div>

                        {apiError && (
                            <div className="rounded-md bg-red-50 p-3 text-sm font-medium text-red-600 border border-red-100">
                                {apiError}
                            </div>
                        )}

                        <div className="grid grid-cols-2 gap-4 mt-4">
                            <Button
                                type="button"
                                variant="outline"
                                onClick={handleClickRegister}
                                className="w-full h-11 text-base border-slate-300 text-slate-700 hover:bg-slate-100 transition-all"
                                disabled={isLoading}
                            >
                                Sign Up
                            </Button>
                            <Button
                                type="submit"
                                className="w-full h-11 text-base bg-indigo-600 hover:bg-indigo-700 text-white shadow-sm transition-all"
                                disabled={isLoading}
                            >
                                {isLoading ? (
                                    <>
                                        <Loader2 className="mr-2 h-5 w-5 animate-spin" />
                                        Signing In...
                                    </>
                                ) : (
                                    "Sign In"
                                )}
                            </Button>
                        </div>
                    </form>
                </CardContent>
            </Card>
        </div>
    );
}
