/** Public account data only. Tokens are deliberately excluded from frontend state. */
export interface AuthUser {
  readonly id: number;
  readonly username: string;
  readonly fullName: string;
  readonly role: string;
  readonly avatarUrl: string | null;
}

export interface SignInCredentials {
  readonly username: string;
  readonly password: string;
}

export interface SignUpDetails {
  readonly fullName: string;
  readonly phoneNumber: string;
  readonly email: string | null;
  readonly password: string;
}
