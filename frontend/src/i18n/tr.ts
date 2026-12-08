/**
 * Every piece of interface text lives here instead of inside components.
 * Adding English or Polish later means adding en.ts / pl.ts with the same keys.
 */
export const tr = {
  appName: 'PolishFlow',
  tagline: 'Akıllı Lehçe Kelime Antrenörü',
  common: {
    loading: 'Yükleniyor…',
  },
  landing: {
    title: 'Lehçe kelimeleri kalıcı olarak öğren',
    description:
      'Kendi kelime listeni oluştur, aralıklı tekrar yöntemiyle çalış ve ilerlemeni her gün takip et.',
    getStarted: 'Ücretsiz başla',
    login: 'Giriş yap',
  },
  auth: {
    loginTitle: 'Tekrar hoş geldin',
    loginSubtitle: 'Kaldığın yerden devam etmek için giriş yap.',
    registerTitle: 'Hesap oluştur',
    registerSubtitle: 'Lehçe kelime öğrenmeye bugün başla.',
    username: 'Kullanıcı adı',
    email: 'E-posta',
    password: 'Şifre',
    passwordConfirm: 'Şifre (tekrar)',
    passwordHint: 'En az 8 karakter',
    loginButton: 'Giriş yap',
    loggingIn: 'Giriş yapılıyor…',
    registerButton: 'Hesap oluştur',
    registering: 'Hesap oluşturuluyor…',
    noAccount: 'Hesabın yok mu?',
    hasAccount: 'Zaten hesabın var mı?',
    goToRegister: 'Hesap oluştur',
    goToLogin: 'Giriş yap',
    logout: 'Çıkış yap',
  },
  validation: {
    required: 'Bu alan zorunludur.',
    emailInvalid: 'Geçerli bir e-posta adresi girin.',
    usernameLength: 'Kullanıcı adı 3 ile 50 karakter arasında olmalıdır.',
    usernameCharacters: 'Kullanıcı adı yalnızca harf, rakam, nokta, alt çizgi ve tire içerebilir.',
    passwordLength: 'Şifre 8 ile 72 karakter arasında olmalıdır.',
    passwordMismatch: 'Şifreler eşleşmiyor.',
  },
  errors: {
    VALIDATION_FAILED: 'Lütfen girdiğiniz bilgileri kontrol edin.',
    MALFORMED_REQUEST: 'İstek işlenemedi. Lütfen tekrar deneyin.',
    INVALID_CREDENTIALS: 'E-posta veya şifre hatalı.',
    UNAUTHORIZED: 'Oturumunuzun süresi doldu. Lütfen tekrar giriş yapın.',
    NOT_FOUND: 'Aradığınız kayıt bulunamadı.',
    METHOD_NOT_ALLOWED: 'Bu işlem desteklenmiyor.',
    EMAIL_TAKEN: 'Bu e-posta adresi zaten kayıtlı.',
    USERNAME_TAKEN: 'Bu kullanıcı adı zaten alınmış.',
    CONFLICT: 'Bu kayıt zaten mevcut.',
    INTERNAL_ERROR: 'Beklenmeyen bir hata oluştu. Lütfen daha sonra tekrar deneyin.',
    NETWORK_ERROR: 'Sunucuya ulaşılamıyor. İnternet bağlantınızı kontrol edin.',
  },
  dashboard: {
    title: 'Panel',
    welcome: (username: string) => `Hoş geldin, ${username}!`,
    comingSoon: 'Kelime listen, tekrarların ve istatistiklerin yakında burada olacak.',
  },
}
