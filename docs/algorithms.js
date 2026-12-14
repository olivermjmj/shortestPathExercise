// Pure graph and trace logic. UI rendering lives in app.js.
export class JavaRandom {
  constructor(seed) { this.seed = (BigInt(seed) ^ 0x5DEECE66Dn) & ((1n << 48n) - 1n); }
  next(bits) { this.seed = (this.seed * 0x5DEECE66Dn + 11n) & ((1n << 48n) - 1n); return Number(this.seed >> (48n - BigInt(bits))); }
  nextInt(bound) {
    if ((bound & -bound) === bound) return (bound * this.next(31)) >> 31;
    let bits, val;
    do { bits = this.next(31); val = bits % bound; } while (bits - val + (bound - 1) > 2147483647);
    return val;
  }
}

export function grid(size, seed = 42) {
  const rng = new JavaRandom(seed);
  const nodes = Array.from({length: size * size}, (_, id) => ({id, x: id % size, y: Math.floor(id / size), name: String(id + 1), edges: []}));
  // Matches Main.connectNodes: row-major, then up, down, left, right.
  for (const n of nodes) for (const [dx, dy] of [[0,-1],[0,1],[-1,0],[1,0]]) {
    const x = n.x + dx, y = n.y + dy;
    if (x >= 0 && y >= 0 && x < size && y < size) n.edges.push({to: y * size + x, weight: rng.nextInt(10) + 1});
  }
  return {nodes, size};
}

export function shortestTrace(graph, start, goal, algorithm = 'dijkstra', zero = false) {
  const {nodes} = graph, dist = Array(nodes.length).fill(Infinity), prev = Array(nodes.length).fill(null);
  const visited = new Set(), queue = [], frames = [], order = [];
  let attempts = 0, updates = 0, seq = 0, current = null, edge = null, outcome = null;
  const h = id => algorithm === 'astar' && !zero ? Math.abs(nodes[id].x - nodes[goal].x) + Math.abs(nodes[id].y - nodes[goal].y) : 0;
  const snapshot = (message, line) => frames.push({message, line, dist: [...dist], prev: [...prev], visited: [...visited], queue: queue.map(q => ({...q})).sort((a,b) => a.priority-b.priority || a.seq-b.seq), current, edge: edge && {...edge}, order: [...order], attempts, updates, outcome});
  const push = (id,g) => queue.push({id,g,h:h(id),priority:g+h(id),seq:seq++});
  dist[start] = 0; push(start,0);
  snapshot(`Initialize ${nodes[start].name}: dist = 0. Add it to the priority queue.`, 'init');
  while (queue.length) {
    queue.sort((a,b) => a.priority-b.priority || a.seq-b.seq);
    const item = queue.shift(); current = item.id; edge = null;
    snapshot(`Poll ${nodes[current].name} with ${algorithm === 'astar' ? `g=${item.g}, h=${item.h}, f=${item.priority}` : `priority ${item.g}`}.`, 'poll');
    // Both Java methods check the destination before checking visited.
    if (current === goal) { outcome = 'found'; snapshot(`Destination ${nodes[goal].name} was polled. Stop and reconstruct the path.`, 'goal'); break; }
    if (visited.has(current)) { snapshot(`Skip stale queue entry for already visited ${nodes[current].name}.`, 'skip'); continue; }
    visited.add(current); order.push(current);
    snapshot(`Mark ${nodes[current].name} visited; inspect its outgoing neighbors.`, 'visit');
    for (const {to,weight} of nodes[current].edges) {
      attempts++; const candidate = item.g + weight, old = dist[to];
      edge = {from:current,to,weight,candidate,accepted:candidate < old};
      snapshot(`Try ${nodes[current].name} → ${nodes[to].name}: ${item.g} + ${weight} = ${candidate}; previous ${Number.isFinite(old) ? old : '∞'}.`, 'relax');
      if (candidate < old) {
        dist[to] = candidate; prev[to] = current; updates++; push(to,candidate);
        snapshot(`Better route: dist[${nodes[to].name}] = ${candidate}, prev[${nodes[to].name}] = ${nodes[current].name}; enqueue.`, 'update');
      } else snapshot(`No improvement for ${nodes[to].name}; keep its current distance.`, 'reject');
    }
    edge = null;
  }
  if (!outcome) outcome = 'unreachable';
  const path = [];
  if (Number.isFinite(dist[goal])) {
    for (let at = goal; at !== null; at = prev[at]) path.push(at);
    path.reverse();
  }
  current = null; edge = null;
  snapshot(path.length ? `Follow prev backward, then reverse: ${path.map(id => nodes[id].name).join(' → ')}. Total cost ${dist[goal]}.` : 'No path found.', 'path');
  frames[frames.length-1].path = path;
  return {frames, path, cost:dist[goal], explored:order.length, attempts, updates, order};
}

export function traversal(graph, start, mode) {
  const seen = new Set([start]), pending = [start], frames = [], order = [];
  const snap = message => frames.push({message, pending:[...pending], seen:[...seen], order:[...order], current:order.at(-1) ?? null});
  snap(`Put ${graph.nodes[start].name} in the ${mode === 'bfs' ? 'queue' : 'stack'}.`);
  while (pending.length) {
    const id = mode === 'bfs' ? pending.shift() : pending.pop(); order.push(id);
    snap(`Visit ${graph.nodes[id].name}.`);
    const neighbors = graph.nodes[id].edges.map(e => e.to).sort((a,b) => a-b);
    for (const to of mode === 'bfs' ? neighbors : neighbors.reverse()) if (!seen.has(to)) {
      seen.add(to); pending.push(to); snap(`Discover ${graph.nodes[to].name}; add it to the ${mode === 'bfs' ? 'queue' : 'stack'}.`);
    }
  }
  return frames;
}
