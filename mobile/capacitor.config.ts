import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.yaoxianglong.billmanager',
  appName: '账单管家',
  webDir: 'www',
  server: {
    url: 'https://www.u4075430.nyat.app:41677',
    cleartext: true,
    androidScheme: 'https',
    allowNavigation: ['www.u4075430.nyat.app', '10.66.66.2']
  },
  ios: {
    contentInset: 'always'
  },
  android: {
    allowMixedContent: true
  },
  plugins: {
    SplashScreen: {
      launchShowDuration: 1200,
      launchAutoHide: true,
      backgroundColor: '#0D1629',
      showSpinner: false,
      splashFullScreen: true,
      splashImmersive: false
    },
    StatusBar: {
      style: 'LIGHT',
      backgroundColor: '#0D1629'
    }
  }
};

export default config;
