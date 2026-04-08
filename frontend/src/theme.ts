import type { GlobalThemeOverrides } from 'naive-ui'

/** 系统主题色 */
export const THEME_PRIMARY = '#1C4D8D'

export const naiveThemeOverrides: GlobalThemeOverrides = {
  common: {
    primaryColor: THEME_PRIMARY,
    primaryColorHover: '#2B5FB0',
    primaryColorPressed: '#153E71',
    primaryColorSuppl: '#3A67A3',
    borderRadius: '12px',
  },
  Card: {
    borderRadius: '12px',
  },
}
