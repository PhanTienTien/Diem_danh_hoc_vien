import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { authService } from '../../services/authService';
import { useToast } from '../../components/ui/Toast';
import { Input } from '../../components/ui/Input';
import { Button } from '../../components/ui/Button';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';

export const RegisterPage: React.FC = () => {
  const [formData, setFormData] = useState({
    username: '',
    email: '',
    fullName: '',
    phoneNumber: '',
    password: '',
    confirmPassword: '',
  });
  const [isLoading, setIsLoading] = useState(false);
  const [showOtp, setShowOtp] = useState(false);
  const { showToast } = useToast();
  const navigate = useNavigate();

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleRegister = async (e: React.FormEvent) => {
    e.preventDefault();

    // Validation theo backend RegisterRequest
    if (!formData.username || formData.username.trim().length === 0) {
      showToast('error', 'Username không được để trống');
      return;
    }

    if (formData.username.length < 3 || formData.username.length > 50) {
      showToast('error', 'Username phải từ 3 đến 50 ký tự');
      return;
    }

    if (!formData.email || formData.email.trim().length === 0) {
      showToast('error', 'Email không được để trống');
      return;
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(formData.email)) {
      showToast('error', 'Email không đúng định dạng');
      return;
    }

    if (!formData.fullName || formData.fullName.trim().length === 0) {
      showToast('error', 'Họ và tên không được để trống');
      return;
    }

    if (!formData.phoneNumber || formData.phoneNumber.trim().length === 0) {
      showToast('error', 'Số điện thoại không được để trống');
      return;
    }

    const phoneRegex = /^(0|\+84)[0-9]{9}$/;
    if (!phoneRegex.test(formData.phoneNumber)) {
      showToast('error', 'Số điện thoại không hợp lệ (VD: 0912345678)');
      return;
    }

    if (!formData.password || formData.password.trim().length === 0) {
      showToast('error', 'Password không được để trống');
      return;
    }

    if (formData.password.length < 6) {
      showToast('error', 'Password phải có ít nhất 6 ký tự');
      return;
    }

    if (formData.password !== formData.confirmPassword) {
      showToast('error', 'Mật khẩu xác nhận không khớp');
      return;
    }

    setIsLoading(true);

    try {
      await authService.register({
        username: formData.username,
        email: formData.email,
        fullName: formData.fullName,
        phoneNumber: formData.phoneNumber,
        password: formData.password,
      });
      showToast('success', 'Đăng ký thành công! Kiểm tra email để nhận OTP.');
      setShowOtp(true);
    } catch (error: any) {
      console.error('Lỗi chi tiết khi đăng ký:', error);
      console.error('Response data:', error.response?.data);
      const errorMessage = error.response?.data?.message || 'Đăng ký thất bại';
      showToast('error', errorMessage);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-100">
      <Card className="w-full max-w-md">
        <CardHeader>
          <CardTitle className="text-center">Đăng Ký</CardTitle>
        </CardHeader>
        <CardContent>
          {!showOtp ? (
            <form onSubmit={handleRegister} className="space-y-4">
              <Input
                label="Tên đăng nhập"
                name="username"
                type="text"
                value={formData.username}
                onChange={handleChange}
                placeholder="3-50 ký tự"
              />
              <Input
                label="Email"
                name="email"
                type="email"
                value={formData.email}
                onChange={handleChange}
                placeholder="Nhập email của bạn"
              />
              <Input
                label="Họ và tên"
                name="fullName"
                type="text"
                value={formData.fullName}
                onChange={handleChange}
                placeholder="Nhập họ và tên đầy đủ"
              />
              <Input
                label="Số điện thoại"
                name="phoneNumber"
                type="tel"
                value={formData.phoneNumber}
                onChange={handleChange}
                placeholder="VD: 0912345678"
              />
              <Input
                label="Mật khẩu"
                name="password"
                type="password"
                value={formData.password}
                onChange={handleChange}
                placeholder="Tối thiểu 6 ký tự"
              />
              <Input
                label="Xác nhận mật khẩu"
                name="confirmPassword"
                type="password"
                value={formData.confirmPassword}
                onChange={handleChange}
                placeholder="Nhập lại mật khẩu"
              />
              <Button type="submit" className="w-full" disabled={isLoading}>
                {isLoading ? 'Đang đăng ký...' : 'Đăng Ký'}
              </Button>
            </form>
          ) : (
            <VerifyOtpForm email={formData.email} onSuccess={() => navigate('/login')} />
          )}
          <div className="mt-4 text-center">
            <p className="text-sm text-gray-600">
              Đã có tài khoản?{' '}
              <Link to="/login" className="text-blue-600 hover:underline">
                Đăng nhập ngay
              </Link>
            </p>
          </div>
        </CardContent>
      </Card>
    </div>
  );
};

const VerifyOtpForm: React.FC<{ email: string; onSuccess: () => void }> = ({ email, onSuccess }) => {
  const [otp, setOtp] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [canResend, setCanResend] = useState(false);
  const [countdown, setCountdown] = useState(60);
  const { showToast } = useToast();

  React.useEffect(() => {
    const timer = setInterval(() => {
      setCountdown((prev) => {
        if (prev <= 1) {
          clearInterval(timer);
          setCanResend(true);
          return 0;
        }
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(timer);
  }, []);

  const handleVerify = async (e: React.FormEvent) => {
    e.preventDefault();

    if (otp.length !== 6 || !/^[0-9]{6}$/.test(otp)) {
      showToast('error', 'Mã OTP phải là 6 chữ số');
      return;
    }

    setIsLoading(true);

    try {
      await authService.verifyOtp({ email, otp });
      showToast('success', 'Xác thực OTP thành công!');
      onSuccess();
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Xác thực OTP thất bại');
    } finally {
      setIsLoading(false);
    }
  };

  const handleResend = async () => {
    try {
      await authService.resendOtp(email);
      showToast('success', 'Đã gửi lại OTP!');
      setCanResend(false);
      setCountdown(60);
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Gửi lại OTP thất bại');
    }
  };

  return (
    <div className="space-y-4">
      <p className="text-sm text-gray-600 text-center">
        Nhập mã OTP đã gửi đến email của bạn
      </p>
      <form onSubmit={handleVerify} className="space-y-4">
        <Input
          label="Mã OTP"
          type="text"
          value={otp}
          onChange={(e) => setOtp(e.target.value)}
          required
          placeholder="Nhập 6 chữ số"
        />
        <Button type="submit" className="w-full" disabled={isLoading}>
          {isLoading ? 'Đang xác thực...' : 'Xác Thực'}
        </Button>
      </form>
      <div className="text-center">
        {canResend ? (
          <button
            onClick={handleResend}
            className="text-blue-600 hover:underline text-sm"
          >
            Gửi lại OTP
          </button>
        ) : (
          <p className="text-sm text-gray-500">
            Gửi lại OTP sau {countdown} giây
          </p>
        )}
      </div>
    </div>
  );
};
