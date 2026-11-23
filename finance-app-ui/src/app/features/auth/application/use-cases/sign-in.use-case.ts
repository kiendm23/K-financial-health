import { AuthUser, SignInCredentials } from '../../domain/models/auth-user';
import { AuthRepository } from '../../domain/repositories/auth.repository';

export class SignInUseCase {
  constructor(private readonly repository: AuthRepository) {}

  execute(credentials: SignInCredentials): Promise<AuthUser> {
    return this.repository.signIn({ ...credentials, username: credentials.username.trim() });
  }
}
