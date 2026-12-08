import { Pipe, PipeTransform } from '@angular/core';
import { avatarTone, initials } from '../utils/format';

@Pipe({
  name: 'initials',
  standalone: true
})
export class InitialsPipe implements PipeTransform {
  transform(fullName: string | null | undefined): string {
    return initials(fullName);
  }
}

@Pipe({
  name: 'avatarBg',
  standalone: true
})
export class AvatarBgPipe implements PipeTransform {
  transform(fullName: string | null | undefined): string {
    return avatarTone(fullName).background;
  }
}

@Pipe({
  name: 'avatarFg',
  standalone: true
})
export class AvatarFgPipe implements PipeTransform {
  transform(fullName: string | null | undefined): string {
    return avatarTone(fullName).color;
  }
}
