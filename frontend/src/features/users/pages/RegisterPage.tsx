import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { zodResolver } from "@hookform/resolvers/zod";
import { Loader2, LockKeyhole } from "lucide-react";
import { useForm } from "react-hook-form";
import { useNavigate } from "react-router-dom";
import * as z from "zod";
import { useRegister } from "../hooks/useRegister";

export const registerSchema = z
    .object({
        email: z.string().email({ message: "Invalid email address" }),
        password: z
            .string()
            .min(8, { message: "Password must be between 8 and 64 characters" })
            .max(64, { message: "Password must be between 8 and 64 characters" })
            .regex(/^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d@$!%*#?&]+$/, {
                message: "Password must contain at least one letter and one number",
            }),
        firstName: z.string().min(1, { message: "First name is required" }),
        lastName: z.string().min(1, { message: "Last name is required" }),
        passwordConfirmation: z.string().min(1, { message: "Password confirmation is required" }),
    })
    .refine((data) => data.password === data.passwordConfirmation, {
        message: "Passwords do not match",
        path: ["passwordConfirmation"],
    });

type RegisterFormValues = z.infer<typeof registerSchema>;

export function RegisterPage() {
    const { mutate: submit, apiError, isLoading } = useRegister();
    const navigate = useNavigate();

    const handleClickLogin = () => {
        navigate("/login");
    };

    const {
        register,
        handleSubmit,
        formState: { errors },
    } = useForm<RegisterFormValues>({
        resolver: zodResolver(registerSchema),
    });

    return (
        <div className="flex min-h-screen w-full items-center justify-center bg-background p-4">
            <Card className="w-full max-w-[420px] border-t-4 border-t-accent border-border shadow-lg">
                <CardHeader className="space-y-2 text-center pb-6">
                    <div className="mx-auto mb-2 flex h-12 w-12 items-center justify-center rounded-2xl bg-primary shadow-lg ring-1 ring-primary/20">
                        <LockKeyhole className="h-6 w-6 text-accent" />
                    </div>
                    <CardTitle className="text-2xl font-bold tracking-tight text-card-foreground">
                        Sign Up
                    </CardTitle>
                    <CardDescription className="text-base text-muted-foreground">
                        Enter your credentials to access the platform
                    </CardDescription>
                </CardHeader>
                <CardContent>
                    <form onSubmit={handleSubmit(submit)} className="space-y-5">
                        <div className="space-y-5">
                            <div className="grid grid-cols-2 gap-4">
                                <div className="space-y-2 text-left">
                                    <Label htmlFor="firstName" className="text-foreground">
                                        First Name
                                    </Label>
                                    <Input
                                        id="firstName"
                                        type="text"
                                        placeholder="John"
                                        className="h-11 border-input focus-visible:border-ring focus-visible:ring-ring/30"
                                        {...register("firstName")}
                                    />
                                    {errors.firstName && (
                                        <p className="text-sm font-medium text-destructive">
                                            {errors.firstName.message}
                                        </p>
                                    )}
                                </div>

                                <div className="space-y-2 text-left">
                                    <Label htmlFor="lastName" className="text-foreground">
                                        Last Name
                                    </Label>
                                    <Input
                                        id="lastName"
                                        type="text"
                                        placeholder="Doe"
                                        className="h-11 border-input focus-visible:border-ring focus-visible:ring-ring/30"
                                        {...register("lastName")}
                                    />
                                    {errors.lastName && (
                                        <p className="text-sm font-medium text-destructive">
                                            {errors.lastName.message}
                                        </p>
                                    )}
                                </div>
                            </div>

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

                            <div className="space-y-2 text-left">
                                <Label htmlFor="passwordConfirmation" className="text-foreground">
                                    Confirm Password
                                </Label>
                                <Input
                                    id="passwordConfirmation"
                                    type="password"
                                    className="h-11 border-input focus-visible:border-ring focus-visible:ring-ring/30"
                                    placeholder="••••••••"
                                    {...register("passwordConfirmation")}
                                />
                                {errors.passwordConfirmation && (
                                    <p className="text-sm font-medium text-destructive">
                                        {errors.passwordConfirmation.message}
                                    </p>
                                )}
                            </div>

                            {apiError && (
                                <div className="rounded-md border border-destructive/30 bg-destructive/10 p-3 text-sm font-medium text-destructive">
                                    {apiError}
                                </div>
                            )}
                        </div>

                        <div className="grid grid-cols-2 gap-4 mt-4">
                            <Button
                                type="button"
                                variant="outline"
                                onClick={handleClickLogin}
                                className="w-full h-11 text-base border-border text-foreground hover:bg-muted transition-all"
                                disabled={isLoading}
                            >
                                Sign In
                            </Button>
                            <Button
                                type="submit"
                                className="h-11 w-full bg-primary text-base text-primary-foreground shadow-sm transition-all hover:bg-primary/90"
                                disabled={isLoading}
                            >
                                {isLoading ? (
                                    <>
                                        <Loader2 className="mr-2 h-5 w-5 animate-spin" />
                                        Signing Up...
                                    </>
                                ) : (
                                    "Sign Up"
                                )}
                            </Button>
                        </div>
                    </form>
                </CardContent>
            </Card>
        </div>
    );
}
