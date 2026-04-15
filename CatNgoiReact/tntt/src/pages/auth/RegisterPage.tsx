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

    if (formData.password !== formData.confirmPassword) {
      showToast('error', 'Mật khẩu xác nhận không khớp');
      return;
    }

    if (formData.password.length < 6) {
      showToast('error', 'Mật khẩu phải có ít nhất 6 ký tự');
      return;
    }

    setIsLoading(true);

    try {
      await authService.register({
        username: formData.username,
        email: formData.email,
        password: formData.password,
      });
      showToast('success', 'Đăng ký thành công! Kiểm tra email để nhận OTP.');
      setShowOtp(true);
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Đăng ký thất bại');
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
                required
                placeholder="3-50 ký tự"
                minLength={3}
                maxLength={50}
              />
              <Input
                label="Email"
                name="email"
                type="email"
                value={formData.email}
                onChange={handleChange}
                required
                placeholder="Nhập email của bạn"
              />
              <Input
                label="Mật khẩu"
                name="password"
                type="password"
                value={formData.password}
                onChange={handleChange}
                required
                placeholder="Tối thiểu 6 ký tự"
                minLength={6}
              />
              <Input
                label="Xác nhận mật khẩu"
                name="confirmPassword"
                type="password"
                value={formData.confirmPassword}
                onChange={handleChange}
                required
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
          maxLength={6}
          pattern="[0-9]{6}"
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
