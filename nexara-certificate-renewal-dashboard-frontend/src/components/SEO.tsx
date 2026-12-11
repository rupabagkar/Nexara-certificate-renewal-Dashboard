/**
 * SEO Component
 * Manages meta tags, Open Graph, and Twitter Cards via direct DOM updates
 * (no next/head — this is a plain React DOM app, not Next.js)
 */
import { useEffect } from 'react';

export interface SEOProps {
  title: string;
  description?: string;
  image?: string;
  url?: string;
  type?: 'website' | 'article' | 'profile';
  author?: string;
  publishedTime?: string;
  modifiedTime?: string;
  noindex?: boolean;
  nofollow?: boolean;
  canonical?: string;
}

function upsertMetaTag(attr: 'name' | 'property', key: string, content: string) {
  let el = document.querySelector(`meta[${attr}="${key}"]`);
  if (!el) {
    el = document.createElement('meta');
    el.setAttribute(attr, key);
    document.head.appendChild(el);
  }
  el.setAttribute('content', content);
}

function upsertLinkTag(rel: string, href: string) {
  let el = document.querySelector(`link[rel="${rel}"]`);
  if (!el) {
    el = document.createElement('link');
    el.setAttribute('rel', rel);
    document.head.appendChild(el);
  }
  el.setAttribute('href', href);
}

export function SEO({
  title,
  description = 'Welcome to MyApp',
  image = 'https://example.com/og-image.png',
  url,
  type = 'website',
  author,
  publishedTime,
  modifiedTime,
  noindex = false,
  nofollow = false,
  canonical
}: SEOProps) {
  const fullTitle = `${title} | MyApp`;
  const currentUrl = url || (typeof window !== 'undefined' ? window.location.href : 'https://example.com');
  const canonicalUrl = canonical || currentUrl;

  useEffect(() => {
    document.title = fullTitle;
    upsertMetaTag('name', 'description', description);
    if (noindex || nofollow) {
      upsertMetaTag('name', 'robots', `${noindex ? 'noindex' : 'index'},${nofollow ? 'nofollow' : 'follow'}`);
    }
    upsertLinkTag('canonical', canonicalUrl);

    // Open Graph
    upsertMetaTag('property', 'og:type', type);
    upsertMetaTag('property', 'og:title', fullTitle);
    upsertMetaTag('property', 'og:description', description);
    upsertMetaTag('property', 'og:image', image);
    upsertMetaTag('property', 'og:url', currentUrl);
    upsertMetaTag('property', 'og:site_name', 'MyApp');
    if (publishedTime) upsertMetaTag('property', 'article:published_time', publishedTime);
    if (modifiedTime) upsertMetaTag('property', 'article:modified_time', modifiedTime);
    if (author) upsertMetaTag('property', 'article:author', author);

    // Twitter Card
    upsertMetaTag('name', 'twitter:card', 'summary_large_image');
    upsertMetaTag('name', 'twitter:title', fullTitle);
    upsertMetaTag('name', 'twitter:description', description);
    upsertMetaTag('name', 'twitter:image', image);
  }, [fullTitle, description, image, currentUrl, canonicalUrl, type, author, publishedTime, modifiedTime, noindex, nofollow]);

  return null;
}

/**
 * Generate structured data (JSON-LD)
 */
export function generateStructuredData(data: Record<string, unknown>) {
  return (
    <script
      type="application/ld+json"
      dangerouslySetInnerHTML={{ __html: JSON.stringify(data) }}
    />
  );
}

/**
 * Common structured data schemas
 */
export const structuredDataSchemas = {
  organization: (name: string, url: string, logo: string) => ({
    '@context': 'https://schema.org',
    '@type': 'Organization',
    name,
    url,
    logo
  }),

  website: (name: string, url: string) => ({
    '@context': 'https://schema.org',
    '@type': 'WebSite',
    name,
    url
  }),

  article: (title: string, description: string, image: string, author: string, publishedDate: string) => ({
    '@context': 'https://schema.org',
    '@type': 'Article',
    headline: title,
    description,
    image,
    author: {
      '@type': 'Person',
      name: author
    },
    datePublished: publishedDate
  })
};
