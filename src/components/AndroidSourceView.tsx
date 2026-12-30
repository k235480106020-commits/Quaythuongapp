import { useMemo, useState } from 'react';
import JSZip from 'jszip';
import { Check, Copy, Download, FileCode2, FolderOpen } from 'lucide-react';
import { getAndroidProjectFiles } from '../utils/androidProjectFiles';

export function AndroidSourceView() {
  const files = useMemo(() => getAndroidProjectFiles(), []);
  const [selectedPath, setSelectedPath] = useState<string>(
    () =>
      files.find((f) => f.path.endsWith('LuckyWheelScreen.kt'))?.path ??
      files[0]?.path ??
      ''
  );
  const [copied, setCopied] = useState(false);
  const [downloading, setDownloading] = useState(false);

  const selectedFile = files.find((f) => f.path === selectedPath) ?? files[0];

  const handleCopy = async () => {
    if (!selectedFile) return;
    try {
      await navigator.clipboard.writeText(selectedFile.content);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1800);
    } catch {
      // Clipboard blocked in some sandboxes
    }
  };

  const handleDownloadZip = async () => {
    if (downloading || files.length === 0) return;
    setDownloading(true);
    try {
      const zip = new JSZip();
      files.forEach((file) => {
        zip.file(file.path, file.content);
      });
      const blob = await zip.generateAsync({ type: 'blob' });
      const url = URL.createObjectURL(blob);
      const anchor = document.createElement('a');
      anchor.href = url;
      anchor.download = 'LuckyWheel-Android-Studio.zip';
      document.body.appendChild(anchor);
      anchor.click();
      anchor.remove();
      URL.revokeObjectURL(url);
    } finally {
      setDownloading(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-indigo-950 tracking-tight">
            Mã nguồn Android Studio
          </h1>
          <p className="mt-1 text-sm text-slate-600">
            {files.length} file hoàn chỉnh · Kotlin 2.0.21 · Jetpack Compose · Material Design 3
          </p>
        </div>

        <button
          type="button"
          onClick={handleDownloadZip}
          disabled={downloading || files.length === 0}
          className="inline-flex h-11 items-center justify-center gap-2 rounded-xl bg-violet-800 px-5 text-sm font-semibold text-white hover:bg-violet-900 disabled:bg-slate-300 transition-colors cursor-pointer whitespace-nowrap shrink-0"
        >
          <Download className="w-4 h-4" />
          <span>{downloading ? 'Đang đóng gói...' : 'Tải dự án Android (.zip)'}</span>
        </button>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
        <aside className="lg:col-span-4 rounded-2xl bg-white border border-violet-100 p-3 max-h-[600px] overflow-y-auto">
          <div className="flex items-center gap-2 px-2.5 py-2 text-xs font-semibold text-slate-500">
            <FolderOpen className="w-4 h-4 text-violet-700" />
            <span>Cấu trúc thư mục LuckyWheel/</span>
          </div>
          <div className="mt-1 space-y-0.5">
            {files.map((file) => {
              const shortLabel = file.path.replace(/^LuckyWheel\//, '');
              const isActive = file.path === selectedFile?.path;
              return (
                <button
                  key={file.path}
                  type="button"
                  onClick={() => setSelectedPath(file.path)}
                  className={`w-full flex items-center gap-2 rounded-lg px-2.5 py-2 text-left text-xs font-mono transition-colors cursor-pointer ${
                    isActive
                      ? 'bg-violet-100 text-violet-950 font-medium'
                      : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900'
                  }`}
                >
                  <FileCode2 className="w-3.5 h-3.5 shrink-0 text-violet-600" />
                  <span className="truncate">{shortLabel}</span>
                </button>
              );
            })}
          </div>
        </aside>

        <section className="lg:col-span-8 rounded-2xl bg-slate-950 text-slate-100 overflow-hidden flex flex-col max-h-[600px]">
          <div className="flex items-center justify-between gap-4 px-4 py-3 border-b border-slate-800 bg-slate-900/70">
            <span className="font-mono text-xs text-slate-300 truncate">
              {selectedFile?.path ?? 'Chưa chọn file'}
            </span>
            <button
              type="button"
              onClick={handleCopy}
              className="inline-flex h-8 items-center gap-1.5 rounded-lg bg-slate-800 px-3 text-xs font-medium text-slate-200 hover:bg-slate-700 transition-colors cursor-pointer whitespace-nowrap shrink-0"
            >
              {copied ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
              <span>{copied ? 'Đã sao chép' : 'Sao chép'}</span>
            </button>
          </div>
          <pre className="p-4 text-xs leading-relaxed font-mono overflow-auto flex-1">
            <code>{selectedFile?.content ?? ''}</code>
          </pre>
        </section>
      </div>
    </div>
  );
}
