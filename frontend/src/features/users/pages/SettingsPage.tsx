import { PageHeader } from "@/components/ui/page-header";
import { Settings } from "lucide-react";
import { PasswordSettingsCard } from "../components/PasswordSettingsCard";
import { ProfileSettingsCard } from "../components/ProfileSettingsCard";

export function SettingsPage() {
    return (
        <div className="min-h-screen bg-background py-10">
            <div className="mx-auto px-4 sm:px-6 lg:px-8">
                <PageHeader
                    eyebrow="Account"
                    title="Account Settings"
                    description="Manage your profile information and security preferences."
                    icon={<Settings className="size-6" />}
                />

                <div className="grid grid-cols-1 gap-4 md:grid-cols-2 md:gap-8">
                    <ProfileSettingsCard />
                    <PasswordSettingsCard />
                </div>
            </div>
        </div>
    );
}
