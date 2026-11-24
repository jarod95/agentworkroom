import { asBlob } from 'html-docx-js-typescript'
import { saveAs } from 'file-saver';

export const saveAsDocx = async (content:string, filename:string) => {
  const blob = await asBlob(content, { orientation: 'portrait' });
  if (blob instanceof Blob) {
    saveAs(blob, filename);
  }
}
