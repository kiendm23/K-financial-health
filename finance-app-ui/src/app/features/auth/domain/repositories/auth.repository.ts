import { AuthUser, SignInCredentials, SignUpDetails } from '../models/auth-user';

export abstract class AuthRepository {
  abstract signIn(credentials: SignInCredentials): Promise<AuthUser>;
  abstract signUp(details: SignUpDetails): Promise<AuthUser>;
  abstract getCurrentUser(): Promise<AuthUser>;
  abstract signOut(): Promise<void>;
}
