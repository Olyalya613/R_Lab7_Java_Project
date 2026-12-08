# Лабораторна робота 7

Потрібні повний JDK 21, Maven 3.9+ та Git.
Відкрийте папку з pom.xml у IntelliJ IDEA або VS Code.

~~~powershell
mvn.cmd clean test
java -cp target/classes ShoppingCart
git log --oneline
git diff baseline..main -- src/main/java
~~~

Фінал: 34 виконання, помилок 0. Baseline: 33.
Для початкового коду:
~~~powershell
git switch --detach baseline
mvn.cmd clean test
java -cp target/classes ShoppingCart
git switch main
mvn.cmd clean test
~~~

Порівняння тексту чека:
~~~powershell
Get-Content .\src\test\resources\tickets\sample.txt
Get-Content .\src\test\resources\tickets\rounding.txt
~~~

AGENTS.md і .agents/skills — навчальні файли, що входять до Git-історії.
Сценарій sandbox.sh потребує Linux, bubblewrap і дозволених user namespaces.
Він монтує файлову систему read-only, дозволяє запис тільки ShoppingCart.java,
target і тимчасової папки, вимикає мережу. У разі помилки завершується без fallback.
verify.sh запускає Maven offline, тому залежності мають бути попередньо завантажені.
Конфігурація sandbox та результат її перевірки — у verification/harness.txt.

Перевірки виконано на Java 21.0.13.1 і Maven 3.9.11. Через відсутність ct.sym у середовищі застосовано лише під час перевірки
-Dmaven.compiler.release= -Dmaven.compiler.source=21 -Dmaven.compiler.target=21.
У pom.xml залишено release 21 для повного JDK. Фактичні журнали включено у verification.
