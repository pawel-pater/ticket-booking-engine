import type { User } from '@/common';
import { create } from 'zustand';

interface AuthState {
    isAuthenticated: boolean;
    user: User | null;
    setToken: (token: string) => void;
    setUser: (user: User) => void;
    logout: () => void;
    accessToken: string | null;
}

export const useAuthStore = create<AuthState>((set) => ({
    isAuthenticated: false,
    user: null,
    accessToken: null,

    setToken: (token: string) => set({ accessToken: token }),
    setUser: (user: User) => set({ isAuthenticated: true, user }),
    logout: () => set({ isAuthenticated: false, user: null, accessToken: null }),
}));