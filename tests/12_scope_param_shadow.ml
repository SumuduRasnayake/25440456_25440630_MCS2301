# Scoping program 2: the parameter n of apply shadows the global n
# static: double sees n = 2 from its definition -> 11 * 2
# dynamic: double is called inside apply, where n = 10 -> 11 * 10
# expect ast: (let n 2 (fun double x (* x n) (fun apply n (call double (+ n 1)) (call apply 10))))
# expect check: OK
# expect static: 22
# expect dynamic: 110
let n = 2 in
let fun double(x) = x * n in
let fun apply(n) = double(n + 1) in
apply(10)
