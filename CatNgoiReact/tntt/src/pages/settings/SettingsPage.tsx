import React, { useState, useEffect } from 'react';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';
import { Button } from '../../components/ui/Button';
import { Input } from '../../components/ui/Input';
import { useToast } from '../../components/ui/Toast';
import { usePermissions } from '../../hooks/usePermissions';
import { attendanceConfigService, type AttendanceConfig } from '../../services/attendanceConfigService';
import { Clock, AlertCircle, Save, Settings } from 'lucide-react';

const DAYS_OF_WEEK = [
  { value: 0, label: 'Chủ nhật' },
  { value: 1, label: 'Thứ 2' },
  { value: 2, label: 'Thứ 3' },
  { value: 3, label: 'Thứ 4' },
  { value: 4, label: 'Thứ 5' },
  { value: 5, label: 'Thứ 6' },
  { value: 6, label: 'Thứ 7' },
];

export const SettingsPage: React.FC = () => {
  const [config, setConfig] = useState<AttendanceConfig | null>(null);
  const [dayOfWeek, setDayOfWeek] = useState(0); // Default: Sunday
  const [startTime, setStartTime] = useState('07:30'); // Default: 7:30
  const [lateThreshold, setLateThreshold] = useState('07:40'); // Default: 7:40
  const [description, setDescription] = useState('Mặc định: Sáng Chủ nhật hàng tuần từ 7h30-7h40');
  const [isLoading, setIsLoading] = useState(true);
  const [isSaving, setIsSaving] = useState(false);
  const { showToast } = useToast();
  const { isAdminOrQuanLy } = usePermissions();

  useEffect(() => {
    loadConfig();
  }, []);

  const loadConfig = async () => {
    setIsLoading(true);
    try {
      const response = await attendanceConfigService.getCurrentConfig();
      if (response.success && response.data) {
        setConfig(response.data);
        setDayOfWeek(response.data.dayOfWeek ?? 0);
        setStartTime(response.data.startTime);
        setLateThreshold(response.data.lateThreshold);
        setDescription(response.data.description || '');
      }
    } catch (error) {
      console.error('Error loading config:', error);
      showToast('error', 'Không thể tải cấu hình điểm danh');
    } finally {
      setIsLoading(false);
    }
  };

  const handleSave = async () => {
    if (!isAdminOrQuanLy) {
      showToast('error', 'Bạn không có quyền chỉnh sửa cấu hình');
      return;
    }

    setIsSaving(true);
    try {
      const requestData = {
        dayOfWeek,
        startTime,
        lateThreshold,
        description,
      };

      let response;
      if (config?.id) {
        response = await attendanceConfigService.updateConfig(config.id, {
          ...requestData,
          isActive: true,
        });
      } else {
        response = await attendanceConfigService.saveConfig(requestData);
      }

      if (response.success) {
        showToast('success', 'Cấu hình đã được lưu thành công');
        setConfig(response.data);
      } else {
        showToast('error', response.message || 'Lỗi khi lưu cấu hình');
      }
    } catch (error: any) {
      console.error('Error saving config:', error);
      showToast('error', error.response?.data?.message || 'Lỗi khi lưu cấu hình');
    } finally {
      setIsSaving(false);
    }
  };

  if (isLoading) {
    return (
      <div className="p-6">
        <div className="text-center py-12">Đang tải cấu hình...</div>
      </div>
    );
  }

  return (
    <div className="p-6 max-w-4xl mx-auto">
      <h1 className="text-3xl font-bold text-gray-900 mb-6 flex items-center gap-3">
        <Settings className="w-8 h-8" />
        Cài đặt Hệ thống
      </h1>

      {!isAdminOrQuanLy && (
        <Card className="mb-6 border-yellow-300 bg-yellow-50">
          <CardContent className="p-4">
            <div className="flex items-center gap-2 text-yellow-700">
              <AlertCircle className="w-5 h-5" />
              <span className="font-medium">
                Bạn chỉ có quyền xem cấu hình. Chỉ ADMIN và QUAN_LY_TNTT mới có thể chỉnh sửa.
              </span>
            </div>
          </CardContent>
        </Card>
      )}

      <Card className="mb-6">
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Clock className="w-5 h-5" />
            Cấu hình Giờ vào Lớp
          </CardTitle>
        </CardHeader>
        <CardContent>
          <div className="space-y-6">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Ngày trong tuần
              </label>
              <select
                value={dayOfWeek}
                onChange={(e) => setDayOfWeek(Number(e.target.value))}
                disabled={!isAdminOrQuanLy}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 disabled:bg-gray-100 disabled:cursor-not-allowed"
              >
                {DAYS_OF_WEEK.map((day) => (
                  <option key={day.value} value={day.value}>
                    {day.label}
                  </option>
                ))}
              </select>
              <p className="text-xs text-gray-500 mt-1">
                Ngày diễn ra lớp học và điểm danh (mặc định: Chủ nhật)
              </p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Giờ bắt đầu điểm danh
                </label>
                <Input
                  type="time"
                  value={startTime}
                  onChange={(e) => setStartTime(e.target.value)}
                  disabled={!isAdminOrQuanLy}
                  className="w-full"
                />
                <p className="text-xs text-gray-500 mt-1">
                  Giờ bắt đầu điểm danh (mặc định: 7:30)
                </p>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Ngưỡng đi muộn
                </label>
                <Input
                  type="time"
                  value={lateThreshold}
                  onChange={(e) => setLateThreshold(e.target.value)}
                  disabled={!isAdminOrQuanLy}
                  className="w-full"
                />
                <p className="text-xs text-gray-500 mt-1">
                  Sau giờ này học sinh sẽ bị đánh dấu đi muộn (mặc định: 7:40)
                </p>
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Mô tả
              </label>
              <Input
                type="text"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                disabled={!isAdminOrQuanLy}
                placeholder="Mô tả cấu hình (VD: Cấu hình giờ học mùa hè)"
                className="w-full"
              />
            </div>

            {isAdminOrQuanLy && (
              <div className="flex justify-end pt-4 border-t">
                <Button
                  onClick={handleSave}
                  disabled={isSaving}
                  className="flex items-center gap-2"
                >
                  <Save className="w-4 h-4" />
                  {isSaving ? 'Đang lưu...' : 'Lưu cấu hình'}
                </Button>
              </div>
            )}
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>Thông tin cấu hình hiện tại</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="space-y-3">
            <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
              <span className="text-sm text-gray-600">Ngày trong tuần</span>
              <span className="font-semibold text-purple-600">
                {DAYS_OF_WEEK.find(d => d.value === dayOfWeek)?.label}
              </span>
            </div>
            <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
              <span className="text-sm text-gray-600">Giờ bắt đầu điểm danh</span>
              <span className="font-semibold text-blue-600">{startTime}</span>
            </div>
            <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
              <span className="text-sm text-gray-600">Ngưỡng đi muộn</span>
              <span className="font-semibold text-orange-600">{lateThreshold}</span>
            </div>
            <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
              <span className="text-sm text-gray-600">Trạng thái</span>
              <span className="inline-flex items-center px-2 py-1 bg-green-100 text-green-700 text-xs rounded-full">
                Đang hoạt động
              </span>
            </div>
            {config?.createdAt && (
              <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                <span className="text-sm text-gray-600">Cập nhật lần cuối</span>
                <span className="font-medium text-gray-800">
                  {new Date(config.updatedAt || config.createdAt).toLocaleString('vi-VN')}
                </span>
              </div>
            )}
          </div>
        </CardContent>
      </Card>
    </div>
  );
};
