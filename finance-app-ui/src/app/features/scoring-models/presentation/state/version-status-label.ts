import { ModelVersionStatus } from '../../domain/models/scoring-model';

export function versionStatusLabel(status: ModelVersionStatus): string {
  switch (status) {
    case 'DRAFT':
      return 'Nháp';
    case 'PUBLISHED':
      return 'Đã công bố';
    case 'RETIRED':
      return 'Ngừng sử dụng';
  }
}
