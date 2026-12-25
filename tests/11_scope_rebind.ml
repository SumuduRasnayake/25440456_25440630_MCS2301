# Scoping program 1: base is rebound after addBase is defined
# static: addBase sees base = 100 from its definition -> 5 + 100
# dynamic: addBase sees base = 1, the binding at the call -> 5 + 1
# expect ast: (let base 100 (fun addBase x (+ x base) (let base 1 (call addBase 5))))
# expect check: OK
# expect static: 105
# expect dynamic: 6
let base = 100 in
let fun addBase(x) = x + base in
let base = 1 in
addBase(5)
