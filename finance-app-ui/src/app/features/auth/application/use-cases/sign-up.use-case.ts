import { AuthUser, SignUpDetails } from '../../domain/models/auth-user';
import { AuthRepository } from '../../domain/repositories/auth.repository';

export class SignUpUseCase {
  constructor(private readonly repository: AuthRepository) {}

  execute(details: SignUpDetails): Promise<AuthUser> {
    return this.repository.signUp({
      ...details,
      fullName: details.fullName.trim(),
      phoneNumber: details.phoneNumber.trim(),
      email: details.email?.trim() || null,
    });
  }
}
