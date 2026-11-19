import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { zodResolver } from "@hookform/resolvers/zod";
import { Loader2 } from "lucide-react";
import { useForm } from "react-hook-form";
import z from "zod";
import { useChangePassword } from "../hooks/useChangePassword";

export const changePasswordSchema = z
    .object({
        oldPassword: z
            .string()
            .min(8, { message: "Old password must be between 8 and 64 characters" })
            .max(64, { message: "Old password must be between 8 and 64 characters" })
            .regex(/^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d@$!%*#?&]+$/, {
                message: "Old password must contain at least one letter and one number",
            }),
        newPassword: z
            .string()
            .min(8, { message: "New password must be between 8 and 64 characters" })
            .max(64, { message: "New password must be between 8 and 64 characters" })
            .regex(/^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d@$!%*#?&]+$/, {
                message: "New password must contain at least one letter and one number",
            }),
        confirmNewPassword: z.string(),
    })
    .refine((data) => data.newPassword === data.confirmNewPassword, {
        message: "Passwords do not match",
        path: ["confirmNewPassword"],
    });

type changePasswordFormValues = z.infer<typeof changePasswordSchema>;

export function PasswordSettingsCard() {
    const {
        register,
        handleSubmit,
        reset,
        formState: { errors },
    } = useForm<changePasswordFormValues>({
        resolver: zodResolver(changePasswordSchema),
    });

    const { changePassword, isLoading, apiError } = useChangePassword();

    const onSubmit = handleSubmit(async (data) => {
        const success = await changePassword(data);
        if (success) {
            reset();
        }
    });

    return (
        <Card className="rounded-xl border-t-4 border-t-accent border-border shadow-sm">
            <CardHeader className="space-y-1 pb-4">
                <CardTitle className="text-xl font-semibold text-card-foreground">Security</CardTitle>
                <CardDescription className="text-sm text-muted-foreground">
                    Change your password to keep your account secure.
                </CardDescription>
            </CardHeader>
            <CardContent className="ml-[8px] mr-[8px]">
                <form onSubmit={onSubmit} className="space-y-5 w-full">
                    <div className="space-y-2 text-left w-full">
                        <Label htmlFor="oldPassword" className="text-sm font-medium text-foreground">
                            Current password
                        </Label>
                        <Input
                            id="oldPassword"
                            type="password"
                            placeholder="••••••••"
                            {...register("oldPassword")}
                        />
                        {errors.oldPassword && (
                            <p className="mt-1 text-xs font-medium text-destructive">
                                {errors.oldPassword.message}
                            </p>
                        )}
                    </div>

                    <div className="space-y-2 text-left">
                        <Label htmlFor="newPassword" className="text-sm font-medium text-foreground">
                            New password
                        </Label>
                        <Input
                            id="newPassword"
                            type="password"
                            placeholder="••••••••"
                            {...register("newPassword")}
                        />
                        {errors.newPassword && (
                            <p className="mt-1 text-xs font-medium text-destructive">
                                {errors.newPassword.message}
                            </p>
                        )}
                    </div>

                    <div className="space-y-2 text-left">
                        <Label
                            htmlFor="confirmNewPassword"
                            className="text-sm font-medium text-foreground"
                        >
                            Repeat password
                        </Label>
                        <Input
                            id="confirmNewPassword"
                            type="password"
                            placeholder="••••••••"
                            {...register("confirmNewPassword")}
                        />
                        {errors.confirmNewPassword && (
                            <p className="mt-1 text-xs font-medium text-destructive">
                                {errors.confirmNewPassword.message}
                            </p>
                        )}
                    </div>

                    {apiError && (
                        <div className="rounded-lg border border-destructive/30 bg-destructive/10 p-3 text-sm font-medium text-destructive">
                            {apiError}
                        </div>
                    )}

                    <div className="pt-2">
                        <Button
                            type="submit"
                            className="h-10 w-full cursor-pointer bg-primary font-medium text-primary-foreground transition-colors hover:bg-primary/90"
                            disabled={isLoading}
                        >
                            {isLoading ? (
                                <>
                                    <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                                    Updating password...
                                </>
                            ) : (
                                "Change Password"
                            )}
                        </Button>
                    </div>
                </form>
            </CardContent>
        </Card>
    );
}
