import type { UserChangePasswordRequest } from "./userChangePasswordRequest";

export interface UserChangePasswordForm extends UserChangePasswordRequest {
    confirmNewPassword: string;
}