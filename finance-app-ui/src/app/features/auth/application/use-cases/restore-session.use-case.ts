import { AuthUser } from '../../domain/models/auth-user';
import { AuthRepository } from '../../domain/repositories/auth.repository';

export class RestoreSessionUseCase {
  constructor(private readonly repository: AuthRepository) {}

  execute(): Promise<AuthUser> {
    return this.repository.getCurrentUser();
  }
}
