export const analytics = {
  track(event: string, properties?: any) {
    if (typeof window === 'undefined') return;

    // Google Analytics 4
    if (window.gtag) {
      window.gtag('event', event, properties);
    }

    // Mixpanel
    if (window.mixpanel) {
      window.mixpanel.track(event, properties);
    }
  },

  page(path: string) {
    if (typeof window === 'undefined') return;

    if (window.gtag) {
      window.gtag('config', import.meta.env.VITE_GA_ID, { page_path: path });
    }
  },
  
  identify(userId: string, traits?: any) {
    if (typeof window === 'undefined') return;
    
    if (window.mixpanel) {
      window.mixpanel.identify(userId);
      if (traits) window.mixpanel.people.set(traits);
    }
  }
};

declare global {
  interface Window {
    gtag?: any;
    mixpanel?: any;
  }
}