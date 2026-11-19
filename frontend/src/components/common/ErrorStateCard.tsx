import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { AlertCircle, RotateCcw } from "lucide-react";

interface ErrorStateCardProps {
    title?: string;
    message: string;
    onRetry?: () => void;
}

export function ErrorStateCard({
    title = "Something went wrong",
    message,
    onRetry,
}: ErrorStateCardProps) {
    return (
        <Card className="border-red-200/80 bg-red-50/50 shadow-none">
            <CardContent className="flex flex-col items-center justify-center py-12 px-6 text-center">
                <div className="mb-3 flex h-11 w-11 items-center justify-center rounded-full bg-red-100 text-red-600">
                    <AlertCircle className="h-5 w-5" />
                </div>

                <h3 className="text-base font-semibold text-slate-900">{title}</h3>
                <p className="mt-1 max-w-md text-sm text-slate-600">{message}</p>

                {onRetry && (
                    <Button
                        type="button"
                        variant="outline"
                        size="sm"
                        onClick={onRetry}
                        className="mt-5 border-red-200 bg-white text-slate-800 hover:bg-red-50"
                    >
                        <RotateCcw className="mr-1.5 h-4 w-4" />
                        Try again
                    </Button>
                )}
            </CardContent>
        </Card>
    );
}
