import { useState } from 'react';

export function FileUpload({ accept = 'image/*', maxSize = 5 * 1024 * 1024, onUpload }: { accept?: string; maxSize?: number; onUpload: (url: string) => void }) {
  const [uploading, setUploading] = useState(false);
  const [preview, setPreview] = useState<string | null>(null);

  const handleUpload = async (file: File) => {
    if (file.size > maxSize) {
      alert('File too large');
      return;
    }

    setUploading(true);
    const formData = new FormData();
    formData.append('file', file);

    try {
      const response = await fetch('/api/upload', {
        method: 'POST',
        body: formData
      });
      const data = await response.json();
      onUpload(data.url);
    } catch (error) {
      console.error('Upload failed:', error);
    } finally {
      setUploading(false);
    }
  };

  return (
    <div>
      <input
        type="file"
        accept={accept}
        onChange={(e) => {
          const file = e.target.files?.[0];
          if (file) {
            setPreview(URL.createObjectURL(file));
            handleUpload(file);
          }
        }}
      />
      {preview && <img src={preview} alt="Preview" className="mt-2 w-32 h-32 object-cover" />}
      {uploading && <p>Uploading...</p>}
    </div>
  );
}