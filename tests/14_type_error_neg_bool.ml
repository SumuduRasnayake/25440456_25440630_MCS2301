# Type error: unary minus applied to a bool
# expect ast: (let b (< 3 4) (% (neg b) 2))
# expect check: TYPE ERROR
let b = 3 < 4 in -b % 2
