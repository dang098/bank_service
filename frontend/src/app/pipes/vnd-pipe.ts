import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'vnd',
})
export class VndPipe implements PipeTransform {
  transform(value: number | null | undefined): string {
    if (value == null) {
      return '0đ';
    }
    return value.toLocaleString('vi-VN') + 'đ';
  }
}
