/** The backend returns DTOs directly, without a response envelope. */
export interface AuthHttpResponse {
  readonly userId: number;
  readonly username: string;
  readonly fullName: string;
  readonly role: string;
  readonly avatarUrl: string | null;
  // The response also contains tokens. The repository never reads or stores them.
}

export interface CurrentUserHttpResponse {
  readonly userId: number;
  readonly fullName: string;
  readonly email: string | null;
  readonly phoneNumber: string;
  readonly role: string;
  readonly isActive: boolean;
  readonly avatarUrl: string | null;
}
