import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { useAuthStore } from "@/features/auth/store/useAuthStore";
import { zodResolver } from "@hookform/resolvers/zod";
import { Loader2 } from "lucide-react";
import { useForm } from "react-hook-form";
import z from "zod";
import { useUpdateProfile } from "../hooks/useUpdateProfile";

export const updateProfileSchema = z.object({
    email: z.email({ message: "Invalid email address" }),
    firstName: z.string(),
    lastName: z.string(),
});

type UpdateProfileFormValues = z.infer<typeof updateProfileSchema>;

export function ProfileSettingsCard() {
    const {
        register,
        handleSubmit,
        reset,
        formState: { errors },
    } = useForm<UpdateProfileFormValues>({
        resolver: zodResolver(updateProfileSchema),
    });

    const userId = useAuthStore((state) => state.user?.id);
    const { updateProfile, isLoading, apiError } = useUpdateProfile();

    const onSubmit = handleSubmit(async (data) => {
        if (!userId) {
            return;
        }

        const success = await updateProfile(
            {
                ...data,
                firstName: data.firstName || null,
                lastName: data.lastName || null,
            },
            userId,
        );
        if (success) {
            reset();
        }
    });

    return (
        <Card className="rounded-xl border-t-4 border-t-accent border-border shadow-sm">
            <CardHeader className="space-y-1 pb-4">
                <CardTitle className="text-xl font-semibold text-card-foreground">Profile</CardTitle>
                <CardDescription className="text-sm text-muted-foreground">
                    Change your email, first name and last name to keep data updated.
                </CardDescription>
            </CardHeader>
            <CardContent className="ml-[8px] mr-[8px]">
                <form onSubmit={onSubmit} className="space-y-5 w-full">
                    <div className="space-y-2 text-left w-full">
                        <Label htmlFor="email" className="text-sm font-medium text-foreground">
                            Email
                        </Label>
                        <Input
                            id="email"
                            type="email"
                            placeholder="john@example.com"
                            {...register("email")}
                        />
                        {errors.email && (
                            <p className="mt-1 text-xs font-medium text-destructive">
                                {errors.email.message}
                            </p>
                        )}
                    </div>

                    <div className="space-y-2 text-left">
                        <Label htmlFor="firstName" className="text-sm font-medium text-foreground">
                            First Name
                        </Label>
                        <Input
                            id="firstName"
                            type="text"
                            placeholder="John"
                            {...register("firstName")}
                        />
                        {errors.firstName && (
                            <p className="mt-1 text-xs font-medium text-destructive">
                                {errors.firstName.message}
                            </p>
                        )}
                    </div>

                    <div className="space-y-2 text-left">
                        <Label htmlFor="lastName" className="text-sm font-medium text-foreground">
                            Last Name
                        </Label>
                        <Input
                            id="lastName"
                            type="text"
                            placeholder="Doe"
                            {...register("lastName")}
                        />
                        {errors.lastName && (
                            <p className="mt-1 text-xs font-medium text-destructive">
                                {errors.lastName.message}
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
                                    Updating profile...
                                </>
                            ) : (
                                "Update Profile"
                            )}
                        </Button>
                    </div>
                </form>
            </CardContent>
        </Card>
    );
}
