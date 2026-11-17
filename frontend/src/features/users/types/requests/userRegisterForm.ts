import type { UserRegisterRequest } from "./userRegisterRequest";

export interface UserRegisterForm extends UserRegisterRequest {
    passwordConfirmation: string;
}