/**
 * Carga del catálogo público: búsqueda con filtros (/storefront/products/search) y sugerencias mientras se escribe
 * (/storefront/suggest). Solo GET: no crea datos. Sirve para comparar el índice storefront_product_search contra la
 * consulta en vivo (essenza.storefront.search-index.enabled=false) y para vigilar regresiones.
 *
 *   k6 run perf/storefront-search.k6.js
 *   k6 run -e BASE=https://draco.staging.example -e WORDS=camisa,cafe,zapato -e BRANDS=3,7,9 perf/storefront-search.k6.js
 *
 * Variables:
 *   BASE    draco (por defecto http://localhost:8080), sin /storefront
 *   WORDS   palabras que existan en el catálogo (separadas por coma)
 *   BRANDS  ids de marcas con productos, para probar el filtro de varias marcas
 *   RATE    búsquedas por segundo en el pico (por defecto 30); las sugerencias van al triple (se piden al teclear)
 *
 * Umbrales: p95 de búsqueda < 300 ms y de sugerencias < 150 ms (el mismo SLOW_MS que registra el adaptador), y menos
 * del 1 % de errores. Cada iteración arma una combinación distinta de filtros para no medir solo la caché.
 */
import http from 'k6/http';
import {check} from 'k6';

const BASE = (__ENV.BASE || 'http://localhost:8080').replace(/\/$/, '');
const WORDS = (__ENV.WORDS || 'camisa,cafe,zapato,lino,negro,bolso').split(',').map(w => w.trim()).filter(Boolean);
const BRANDS = (__ENV.BRANDS || '').split(',').map(b => b.trim()).filter(Boolean);
const RATE = Number(__ENV.RATE || 30);
const SORTS = ['', 'NEWEST', 'PRICE_ASC', 'PRICE_DESC', 'DISCOUNT'];

const ramp = (target, exec) => ({
  executor: 'ramping-arrival-rate',
  exec,
  startRate: 1,
  timeUnit: '1s',
  preAllocatedVUs: 20,
  maxVUs: 200,
  stages: [
    {duration: '30s', target},
    {duration: '2m', target},
    {duration: '20s', target: 0},
  ],
});

export const options = {
  scenarios: {
    search: ramp(RATE, 'search'),
    suggest: ramp(RATE * 3, 'suggest'),
  },
  thresholds: {
    'http_req_duration{endpoint:search}': ['p(95)<300', 'p(99)<800'],
    'http_req_duration{endpoint:suggest}': ['p(95)<150', 'p(99)<400'],
    http_req_failed: ['rate<0.01'],
    checks: ['rate>0.99'],
  },
};

const pick = list => list[Math.floor(Math.random() * list.length)];
const chance = p => Math.random() < p;

/** Un comprador filtrando: texto o no, marcas, rango de precio, ofertas, orden y página (como lo arma la tienda). */
export function search() {
  const params = [];
  if (chance(0.6)) params.push(`q=${encodeURIComponent(pick(WORDS))}`);
  if (BRANDS.length && chance(0.3)) {
    const chosen = [...new Set([pick(BRANDS), pick(BRANDS)])].sort((a, b) => a - b);
    params.push(`brand=${chosen.join(',')}`);
  }
  if (chance(0.2)) params.push(`min_price=${pick([0, 10000, 25000])}`, `max_price=${pick([50000, 100000, 500000])}`);
  if (chance(0.15)) params.push('deals=true');
  const sort = pick(SORTS);
  if (sort) params.push(`sort=${sort}`);
  params.push(`page=${chance(0.8) ? 0 : Math.floor(Math.random() * 5)}`, 'size=24');

  const res = http.get(`${BASE}/storefront/products/search?${params.join('&')}`, {
    tags: {endpoint: 'search', name: 'GET /storefront/products/search'},
  });
  check(res, {
    'búsqueda 200': r => r.status === 200,
    'trae productos y conteos': r => {
      const body = r.json();
      return Array.isArray(body && body.products && body.products.items) && body.facets != null;
    },
  });
}

/** Alguien escribiendo: prefijos de 2 o más letras de una palabra del catálogo. */
export function suggest() {
  const word = pick(WORDS);
  const prefix = word.slice(0, 2 + Math.floor(Math.random() * Math.max(1, word.length - 1)));
  const res = http.get(`${BASE}/storefront/suggest?q=${encodeURIComponent(prefix)}`, {
    tags: {endpoint: 'suggest', name: 'GET /storefront/suggest'},
  });
  check(res, {
    'sugerencias 200': r => r.status === 200,
    'a lo sumo 5 productos': r => ((r.json() || {}).products || []).length <= 5,
  });
}
