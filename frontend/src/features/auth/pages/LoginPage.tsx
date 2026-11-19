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
        <div className="flex min-h-screen w-full items-center justify-center bg-background p-4">
            <Card className="w-full max-w-[420px] border-t-4 border-t-accent border-border shadow-lg">
                <CardHeader className="space-y-2 text-center pb-6">
                    <div className="mx-auto mb-2 flex h-12 w-12 items-center justify-center rounded-2xl bg-primary shadow-lg ring-1 ring-primary/20">
                        <LockKeyhole className="h-6 w-6 text-accent" />
                    </div>
                    <CardTitle className="text-2xl font-bold tracking-tight text-card-foreground">
                        Sign In
                    </CardTitle>
                    <CardDescription className="text-base text-muted-foreground">
                        Enter your credentials to access the platform
                    </CardDescription>
                </CardHeader>
                <CardContent>
                    <form onSubmit={handleSubmit(login)} className="space-y-5">
                        <div className="space-y-2 text-left">
                            <Label htmlFor="email" className="text-foreground">
                                Email
                            </Label>
                            <Input
                                id="email"
                                type="email"
                                placeholder="john.doe@example.com"
                                className="h-11 border-input focus-visible:border-ring focus-visible:ring-ring/30"
                                {...register("email")}
                            />
                            {errors.email && (
                                <p className="text-sm font-medium text-destructive">
                                    {errors.email.message}
                                </p>
                            )}
                        </div>

                        <div className="space-y-2 text-left">
                            <Label htmlFor="password" className="text-foreground">
                                Password
                            </Label>
                            <Input
                                id="password"
                                type="password"
                                className="h-11 border-input focus-visible:border-ring focus-visible:ring-ring/30"
                                placeholder="••••••••"
                                {...register("password")}
                            />
                            {errors.password && (
                                <p className="text-sm font-medium text-destructive">
                                    {errors.password.message}
                                </p>
                            )}
                        </div>

                        {apiError && (
                            <div className="rounded-md border border-destructive/30 bg-destructive/10 p-3 text-sm font-medium text-destructive">
                                {apiError}
                            </div>
                        )}

                        <div className="grid grid-cols-2 gap-4 mt-4">
                            <Button
                                type="button"
                                variant="outline"
                                onClick={handleClickRegister}
                                className="h-11 w-full border-border text-base text-foreground transition-all hover:bg-muted"
                                disabled={isLoading}
                            >
                                Sign Up
                            </Button>
                            <Button
                                type="submit"
                                className="h-11 w-full bg-primary text-base text-primary-foreground shadow-sm transition-all hover:bg-primary/90"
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
