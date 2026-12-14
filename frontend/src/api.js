const BASE = 'http://localhost:8080/api';
export async function api(path, options={}) {
  const res = await fetch(`${BASE}${path}`, {
    ...options,
    headers: {'Content-Type':'application/json', ...(options.headers||{})}
  });
  const data = await res.json().catch(()=>({}));
  if(!res.ok) throw new Error(data.message || `Request failed (${res.status})`);
  return data;
}
