# Run-time error: modulo by zero (type-correct, fails in both scoping modes)
# expect ast: (let z (- 5 5) (% 10 z))
# expect check: OK
# expect static: RUNTIME ERROR
# expect dynamic: RUNTIME ERROR
let z = 5 - 5 in 10 % z
