import type { GlobalThemeOverrides } from 'naive-ui'

/** 系统主题色 */
export const THEME_PRIMARY = '#162B46'

export const naiveThemeOverrides: GlobalThemeOverrides = {
  common: {
    primaryColor: THEME_PRIMARY,
    primaryColorHover: '#1e3d62',
    primaryColorPressed: '#0f1f32',
    primaryColorSuppl: '#2a4d73',
  },
}
