/**
 * Filtering and search utilities
 */

export interface FilterOption {
  field: string;
  operator: 'eq' | 'neq' | 'gt' | 'gte' | 'lt' | 'lte' | 'contains' | 'startsWith' | 'endsWith' | 'in';
  value: unknown;
}

export function buildFilterParams(filters: FilterOption[]): Record<string, unknown> {
  const params: Record<string, unknown> = {};
  
  filters.forEach((filter, index) => {
    params[`filter[${index}][field]`] = filter.field;
    params[`filter[${index}][operator]`] = filter.operator;
    params[`filter[${index}][value]`] = filter.value;
  });
  
  return params;
}

export function buildSearchParam(query: string, fields: string[]): Record<string, string> {
  return {
    search: query,
    searchFields: fields.join(',')
  };
}

export function buildSortParam(field: string, order: 'asc' | 'desc' = 'asc'): Record<string, string> {
  return {
    sortBy: field,
    sortOrder: order
  };
}
