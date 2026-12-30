export interface AndroidSourceFile {
  path: string;
  content: string;
  language: string;
}

const rawModules = import.meta.glob<string>(
  '../../LuckyWheel/**/*.{kt,kts,xml,properties,pro,md}',
  { query: '?raw', import: 'default', eager: true }
);

const gitignoreModules = import.meta.glob<string>(
  '../../LuckyWheel/.gitignore',
  { query: '?raw', import: 'default', eager: true }
);

function detectLanguage(path: string): string {
  if (path.endsWith('.kt') || path.endsWith('.kts')) return 'kotlin';
  if (path.endsWith('.xml')) return 'xml';
  if (path.endsWith('.md')) return 'markdown';
  if (path.endsWith('.properties') || path.endsWith('.pro')) return 'properties';
  return 'text';
}

export function getAndroidProjectFiles(): AndroidSourceFile[] {
  const merged = { ...rawModules, ...gitignoreModules };
  return Object.entries(merged)
    .map(([rawPath, content]) => {
      const cleanPath = rawPath.replace(/^(\.\.\/)+LuckyWheel\//, 'LuckyWheel/');
      return {
        path: cleanPath,
        content: typeof content === 'string' ? content : '',
        language: detectLanguage(cleanPath),
      };
    })
    .sort((a, b) => a.path.localeCompare(b.path));
}
