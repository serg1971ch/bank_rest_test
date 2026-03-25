# Сервисы

CardService - Получение списка карт пользователя с пагинацией, Перевод между картами, Проверка статусов карт, Получение баланса карты
<ul>
<li>makeTransfer - Перевод между картами, проверка статусов карт, выполнение перевода, сохранение информации о переводе</li>
<li>getCardBalance(Long cardId, Long userId)-  Получение баланса карты</li>
<li>getUserCardsDto(Long userId, Pageable pageable)- получение списка карт пользователя с пагинацией</li>
<li>blockCard(Long cardId, Long userId)-блокировка карты</li>
<li>Page<Card> getUserCards(Long userId, Pageable pageable)- Получение списка карт пользователя с пагинацией</li>
</ul>

AdminService - создание пользователя, создание карты
<ul>
<li>createCard(Long userId, CreateCardRequest request)-создание карты</li>
<li>updateCardStatus(Long cardId, Card.Status newStatus)- Управление статусом карты</li>
<li>deleteCard(Long cardId)-Удаление карты</li>
<li>User createUser(String username, String password, Role role)-управление пользователем</li>
<li>updateUserRole(Long userId, Role newRole)-обновление ролями</li>
<li>getAllCards(Pageable pageable)-получение всех карт</li>
</ul>