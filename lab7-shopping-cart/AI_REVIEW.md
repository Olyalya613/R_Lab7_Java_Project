# Агентний експеримент

Інструмент: незалежний субагент Codex, read-only.
Prompt: Через git show baseline:src/main/java/ShoppingCart.java переглянь вихідний код. Запропонуй мінімальний patch Extract Method adjustColumnWidth для трьох повторних циклів ширин без зміни API та формату. Порівняй з комітом extract column width calculation. Файли не змінюй, тести не запускай.

Фактична рекомендація: три повторні цикли замінити adjustColumnWidth(width, line/header/footer).
Запропонований цикл обходить columns.length, власний варіант — width.length.
У приватному контракті всі масиви мають 6 елементів, тому результат збігається.
Зауваження про відступи прийнято: у фінальному TicketFormatter header/footer очевидно поза циклом.
Видалення зайвого (int) безпечне через Math.max(int, int).

Рішення: прийнято виділення методу зі збереженням width.length за рекомендованою сигнатурою методички. Повні golden-чеки захищають ширини, підвал, пробіли та роздільник.
Файли власного patch: src/main/java/ShoppingCart.java, verification/03-column-width.txt.
Агент не редагував файли й не запускав тести. Фактичний Maven-прогін виконано основним виконавцем.
Diff: verification/agent-reviewed.diff.
Відкат без переписування історії: git revert 26995d1 на окремій навчальній гілці того етапу. Сучасні залежні коміти можуть потребувати розв’язання конфліктів. Для перегляду кроку достатньо git switch --detach 26995d1.
Harness: запуск bubblewrap завершився exit 1, створення network namespace не дозволено. Ізольоване виконання агента в цьому harness не відбулося, необмежений fallback не застосовувався.
