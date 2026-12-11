/**
 * Pagination utilities
 */
import type { PaginationParams } from '../types';

export const DEFAULT_PAGE_SIZE = 20;

export function createPaginationParams(
  page: number = 1,
  limit: number = DEFAULT_PAGE_SIZE,
  sortBy?: string,
  sortOrder: 'asc' | 'desc' = 'desc'
): PaginationParams {
  return {
    page,
    limit,
    sortBy,
    sortOrder
  };
}

export function calculateTotalPages(total: number, limit: number): number {
  return Math.ceil(total / limit);
}

export function getPageNumbers(currentPage: number, totalPages: number, maxVisible: number = 5): number[] {
  const pages: number[] = [];
  
  let startPage = Math.max(1, currentPage - Math.floor(maxVisible / 2));
  let endPage = Math.min(totalPages, startPage + maxVisible - 1);
  
  if (endPage - startPage < maxVisible - 1) {
    startPage = Math.max(1, endPage - maxVisible + 1);
  }
  
  for (let i = startPage; i <= endPage; i++) {
    pages.push(i);
  }
  
  return pages;
}

export function hasNextPage(currentPage: number, totalPages: number): boolean {
  return currentPage < totalPages;
}

export function hasPreviousPage(currentPage: number): boolean {
  return currentPage > 1;
}
