# Безопасность

Конфигурации и компоненты безопасности: JWT, фильтры, UserDetailsService.

generateToken - создает JWT токен на основе UserDetails

extractUsername - извлекает имя пользователя из токена

extractExpiration - получает дату истечения токена

isTokenValid - проверяет валидность токена

isTokenExpired - проверяет, не истек ли срок действия токена

getAuthorities - получает роли пользователя из токена
