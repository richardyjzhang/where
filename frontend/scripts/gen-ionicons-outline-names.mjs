/**
 * 从 @vicons/ionicons5 生成 Outline 图标名列表（供 IconPicker 使用）
 * 运行: node scripts/gen-ionicons-outline-names.mjs
 */
import { createRequire } from 'node:module'
import { writeFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import { dirname, join } from 'node:path'

const require = createRequire(import.meta.url)
const m = require('@vicons/ionicons5')
const names = Object.keys(m)
  .filter((k) => k.endsWith('Outline'))
  .sort()

const dir = dirname(fileURLToPath(import.meta.url))
const out = join(dir, '../src/data/ionicons5OutlineNames.json')
writeFileSync(out, JSON.stringify(names))
console.log(`Wrote ${names.length} icon names to ${out}`)
