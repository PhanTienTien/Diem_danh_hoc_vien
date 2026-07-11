import React, {useState, useEffect, useRef, useCallback} from 'react';
import {attendanceService} from '../../services/attendanceService';
import {studentService} from '../../services/studentService';
import {classService} from '../../services/classService';
import {attendanceConfigService} from '../../services/attendanceConfigService';
import {useToast} from '../../components/ui/Toast';
import {Button} from '../../components/ui/Button';
import {Input} from '../../components/ui/Input';
import {Card, CardHeader, CardTitle, CardContent} from '../../components/ui/Card';
import {Modal} from '../../components/ui/Modal';
import {usePermissions} from '../../hooks/usePermissions';
import {
    Search,
    QrCode,
    Calendar,
    CheckCircle,
    XCircle,
    Clock,
    AlertCircle,
    Eye,
    Camera,
    Save,
    Users
} from 'lucide-react';
import QRCode from 'react-qr-code';
import jsQR from 'jsqr';
import type {Attendance, AttendanceStatus, Student, Class} from '../../types';
import {toLocalDateString} from '../../utils/date';

// Extract "HH:mm" from ISO datetime string like "2026-07-03T07:30:00".
// Avoids new Date() parsing which some browsers treat as UTC instead of local time.
const formatTime = (isoString?: string | null): string => {
    if (!isoString) return '';
    const t = isoString.split('T')[1];
    return t ? t.substring(0, 5) : '';
};

type AttendanceRecord = {
    studentId: number;
    present: boolean;
    status: 'ON_TIME' | 'LATE' | 'ABSENT' | 'EXCUSED';
    notes: string;
    checkInTime?: string;
    isExisting?: boolean;
    // True only when checkInTime came from a real QR scan/confirm — controls whether
    // checkInTime is sent to the backend, since manual checkbox toggles must not
    // affect the persisted check-in time (see doRecordAttendance on the backend).
    isQrScanned?: boolean;
};

type ScannedStudentData = Student & {
    attendanceStatus?: 'ON_TIME' | 'LATE';
    checkInTime?: string;
};

export const AttendancePage: React.FC = () => {
    const [attendances, setAttendances] = useState<Attendance[]>([]);
    const [students, setStudents] = useState<Student[]>([]);
    const [classes, setClasses] = useState<Class[]>([]);
    const [selectedClass, setSelectedClass] = useState<number | ''>('');
    const [classStudents, setClassStudents] = useState<Student[]>([]);
    const [attendanceData, setAttendanceData] = useState<Record<number, AttendanceRecord>>({});
    const [isLoading, setIsLoading] = useState(true);
    const [selectedDate, setSelectedDate] = useState(() => {
        const today = toLocalDateString(new Date());
        const savedDate = localStorage.getItem('attendanceSelectedDate');
        const savedOn = localStorage.getItem('attendanceSelectedDateSavedOn');
        // Only reuse the saved date if it was saved today (e.g. reload while reviewing
        // a specific date). A pick from a previous day is stale — default to today.
        return savedDate && savedOn === today ? savedDate : today;
    });
    const [statusFilter, setStatusFilter] = useState<'ALL' | AttendanceStatus>('ALL');
    const [showModal, setShowModal] = useState(false);
    const [showQrScanner, setShowQrScanner] = useState(false);
    const [qrInput, setQrInput] = useState('');
    const [scannedStudent, setScannedStudent] = useState<ScannedStudentData | null>(null);
    const [showConfirmModal, setShowConfirmModal] = useState(false);
    const [qrScanType, setQrScanType] = useState<'new' | 'updated' | 'existing'>('new');
    const [qrDetectedAt, setQrDetectedAt] = useState<Date | null>(null);
    const [searchTerm, setSearchTerm] = useState('');
    const [summaryNotes, setSummaryNotes] = useState('');
    const [lateThresholdMinutes, setLateThresholdMinutes] = useState<number>(7 * 60 + 40); // Default 7:40
    // Holds QR-scanned records not yet saved to the server.
    // Prevents silentRefresh (every 10 s) from overwriting optimistic local state.
    const pendingRecords = useRef<Record<number, AttendanceRecord>>({});
    // Always holds the current selectedDate. Async attendance fetches capture the date
    // they were requested for and compare against this ref before applying their result,
    // so a slow/out-of-order response for a date the user has since navigated away from
    // can never overwrite the table with the wrong day's data.
    const currentSelectedDateRef = useRef(selectedDate);
    useEffect(() => {
        currentSelectedDateRef.current = selectedDate;
    }, [selectedDate]);
    // Monotonically increasing counter for getAttendanceByDate calls. Several places
    // fire this request independently (mount, date change, class change, the 10s
    // silentRefresh tick), so responses can arrive out of order. Each fetch captures
    // the counter value at send time and only applies its response if no newer fetch
    // has been issued since — an older, slower response can never overwrite a fresher one.
    const attendanceFetchSeqRef = useRef(0);
    const videoRef = useRef<HTMLVideoElement>(null);
    const canvasRef = useRef<HTMLCanvasElement>(null);
    const {showToast} = useToast();
    const {isUser} = usePermissions();

    // Load attendance config (late threshold) from backend
    const loadAttendanceConfig = async () => {
        try {
            const response = await attendanceConfigService.getCurrentConfig();
            if (response.success && response.data) {
                const config = response.data;
                // Parse lateThreshold (format: "HH:mm")
                const [hours, minutes] = config.lateThreshold.split(':').map(Number);
                const thresholdMinutes = hours * 60 + minutes;
                setLateThresholdMinutes(thresholdMinutes);
                console.log('Loaded late threshold from config:', config.lateThreshold, '=', thresholdMinutes, 'minutes');
            }
        } catch (error) {
            console.error('Error loading attendance config:', error);
            // Keep default 7:40 if failed
        }
    };

    useEffect(() => {
        loadClasses();
        loadStudents();
        loadAttendanceByDate();
        loadAttendanceConfig(); // Load config on mount
    }, []);


    useEffect(() => {
        if (selectedDate) {
            loadAttendanceByDate();
        }
    }, [selectedDate]);

    // Single guarded entry point for fetching attendance-by-date. Discards the response
    // if either the user has since switched to a different date, or a newer fetch for
    // the same date has been issued since (out-of-order response) — see attendanceFetchSeqRef.
    const fetchAttendances = useCallback(async (date: string, opts?: { silent?: boolean }) => {
        const silent = opts?.silent ?? false;
        const seq = ++attendanceFetchSeqRef.current;
        if (!silent) setIsLoading(true);
        const isStale = () => seq !== attendanceFetchSeqRef.current || currentSelectedDateRef.current !== date;
        try {
            const response = await attendanceService.getAttendanceByDate(date);
            if (isStale()) return;
            if (response.success) {
                setAttendances(response.data);
            }
        } catch (error: any) {
            if (!isStale() && !silent) {
                showToast('error', error.response?.data?.message || 'Lỗi khi tải danh sách điểm danh');
            }
        } finally {
            if (!isStale() && !silent) {
                setIsLoading(false);
            }
        }
    }, [showToast]);

    // Auto-refresh attendance every 10s so other accounts' scans become visible
    // without reloading the page. Silent (no isLoading toggle) to avoid table flicker.
    const silentRefresh = useCallback(() => {
        if (!selectedClass) return;
        fetchAttendances(selectedDate, {silent: true});
    }, [selectedDate, selectedClass, fetchAttendances]);

    useEffect(() => {
        const id = setInterval(silentRefresh, 10000);
        return () => clearInterval(id);
    }, [silentRefresh]);

    useEffect(() => {
        localStorage.setItem('attendanceSelectedDate', selectedDate);
        localStorage.setItem('attendanceSelectedDateSavedOn', toLocalDateString(new Date()));
    }, [selectedDate]);

    // If the tab is left open across midnight, roll selectedDate forward to the new
    // day — but only when the user was still viewing "today"; a manually picked past
    // date should not be overridden just because the calendar day advanced.
    // lastKnownTodayRef tracks the day as-of the last check (not the mount day) so this
    // keeps working across *every* midnight the tab survives, not just the first one —
    // comparing against a fixed mount-time day would only ever fire once, then get stuck
    // forever on the day after that (prev would no longer equal the stale mount-day value).
    const lastKnownTodayRef = useRef(toLocalDateString(new Date()));
    useEffect(() => {
        const id = setInterval(() => {
            const currentToday = toLocalDateString(new Date());
            const previousToday = lastKnownTodayRef.current;
            if (currentToday !== previousToday) {
                lastKnownTodayRef.current = currentToday;
                setSelectedDate(prev => (prev === previousToday ? currentToday : prev));
                // Any QR scan confirmed-but-not-saved for the old day must not leak into
                // the new day's table via the pendingRecords fast-path below.
                pendingRecords.current = {};
            }
        }, 60000);
        return () => clearInterval(id);
    }, []);

    useEffect(() => {
        if (selectedClass && classes.length > 0) {
            // classStudents and attendances load independently and race — rendering the
            // table as soon as EITHER resolves (the old behavior) showed every student as
            // unticked until the slower of the two caught up, then flipped to correct once
            // it did. Gate on isLoading until BOTH have settled so the table only ever
            // paints with a complete, consistent snapshot.
            setIsLoading(true);
            Promise.all([
                loadClassStudents(selectedClass),
                // Silent refresh so Account B sees records saved by Account A
                fetchAttendances(selectedDate, {silent: true}),
            ]).finally(() => setIsLoading(false));
        } else {
            setClassStudents([]);
            setAttendanceData({});
        }
    }, [selectedClass, classes]);

    useEffect(() => {
        // Rebuild attendanceData from DB — but protect any pending QR scans or manual edits
        // that haven't been saved yet, otherwise silentRefresh (every 10 s) would overwrite them.
        const newAttendanceData: Record<number, AttendanceRecord> = {};
        classStudents.forEach((student) => {
            if (pendingRecords.current[student.id]) {
                newAttendanceData[student.id] = pendingRecords.current[student.id];
                return;
            }
            const existingAttendance = attendances.find(a => a.student.id === student.id);
            const serverStatus = existingAttendance?.status;
            // Default (no record yet) is ABSENT — teacher must explicitly mark a student
            // present/late/excused; PRESENT/LATE map to the "present" checkbox, ABSENT/EXCUSED don't.
            const present = serverStatus === 'PRESENT' || serverStatus === 'LATE';
            const status: AttendanceRecord['status'] =
                serverStatus === 'PRESENT' ? 'ON_TIME' :
                serverStatus === 'LATE' ? 'LATE' :
                serverStatus === 'EXCUSED' ? 'EXCUSED' :
                'ABSENT';
            newAttendanceData[student.id] = {
                studentId: student.id,
                present,
                status,
                notes: existingAttendance?.notes || '',
                checkInTime: formatTime(existingAttendance?.checkInTime),
                isExisting: !!existingAttendance,
            };
        });
        setAttendanceData(newAttendanceData);
    }, [classStudents, attendances]);

    useEffect(() => {
        if (showQrScanner) {
            startQrScanner();
        } else {
            stopQrScanner();
        }
    }, [showQrScanner]);

    const loadClasses = async () => {
        try {
            const response = await classService.getAllClasses({size: 100});
            if (response.success) {
                setClasses(response.data.content);
            }
        } catch (error: any) {
            showToast('error', error.response?.data?.message || 'Lỗi khi tải danh sách lớp');
        }
    };

    const loadStudents = async () => {
        try {
            const response = await studentService.getAllStudents({status: 'ACTIVE', size: 1000});
            if (response.success) {
                setStudents(response.data.content);
            }
        } catch (error: any) {
            showToast('error', error.response?.data?.message || 'Lỗi khi tải danh sách học sinh');
        }
    };

    const loadClassStudents = async (classId: number) => {
        try {
            // Get academicYear from the selected class, not from current date
            const selectedClassObj = classes.find(c => c.id === classId);
            const academicYear = selectedClassObj?.academicYear;

            const response = await studentService.getStudentsByClass(classId, academicYear);

            if (response.success) {
                setClassStudents(response.data);
            } else {
                setClassStudents([]);
                showToast('error', response.message || 'Không thể tải danh sách học sinh');
            }
        } catch (error: any) {
            showToast('error', error.response?.data?.message || 'Lỗi khi tải danh sách học sinh theo lớp');
            setClassStudents([]);
        }
    };

    const loadAttendanceByDate = () => fetchAttendances(selectedDate);

    const handleRecordAttendance = async (studentId: number, status: AttendanceStatus, notes?: string) => {
        try {
            await attendanceService.recordAttendance({studentId, status, notes});
            showToast('success', 'Điểm danh thành công');
            loadAttendanceByDate();
        } catch (error: any) {
            showToast('error', error.response?.data?.message || 'Lỗi khi điểm danh');
        }
    };

    const handleAttendanceChange = (studentId: number, field: keyof AttendanceRecord, value: any) => {
        setAttendanceData(prev => {
            const now = new Date();
            const currentTime = now.getHours() * 60 + now.getMinutes(); // Minutes since midnight
            // Use lateThreshold from config (loaded from backend), default to 7:40 if not loaded yet
            const isLate = currentTime > lateThresholdMinutes;

            const updated: AttendanceRecord = {
                ...prev[studentId],
                [field]: value,
                // When ticking present, record tick time for display (24h HH:mm, avoids vi-VN AM/PM format)
                checkInTime: field === 'present' && value
                    ? `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
                    : prev[studentId]?.checkInTime,
                // Auto-set status based on config lateThreshold. Unchecking "present" resets
                // status to ABSENT — EXCUSED must be chosen explicitly via the status select.
                status: field === 'present'
                    ? (value ? (isLate ? 'LATE' : 'ON_TIME') : 'ABSENT')
                    : (field === 'status' ? value : prev[studentId]?.status),
                // Manual checkbox toggle is not a QR scan — the new checkInTime it
                // sets above must stay display-only and not reach the backend.
                isQrScanned: field === 'present' ? false : prev[studentId]?.isQrScanned,
            };
            // Pin this edit against the 10s silentRefresh overwriting it before it's saved —
            // same protection QR scans already get (see pendingRecords fast-path below).
            pendingRecords.current[studentId] = updated;
            return {...prev, [studentId]: updated};
        });
    };

    // One-tap status setter for the mobile card buttons and the desktop status select —
    // sets present + status together in one shot (present = true only for ON_TIME/LATE).
    const setStudentStatus = (studentId: number, target: 'ON_TIME' | 'LATE' | 'ABSENT' | 'EXCUSED') => {
        setAttendanceData(prev => {
            const now = new Date();
            const present = target === 'ON_TIME' || target === 'LATE';
            const updated: AttendanceRecord = {
                ...prev[studentId],
                present,
                status: target,
                checkInTime: present
                    ? `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
                    : prev[studentId]?.checkInTime,
                isQrScanned: false,
            };
            pendingRecords.current[studentId] = updated;
            return {...prev, [studentId]: updated};
        });
    };

    const filteredStudents = classStudents.filter(student => {
        if (!searchTerm.trim()) return true;
        const term = searchTerm.toLowerCase();
        return (
            student.studentCode.toLowerCase().includes(term) ||
            student.fullName.toLowerCase().includes(term) ||
            (student.christianName && student.christianName.toLowerCase().includes(term))
        );
    });

    const handleSaveBatchAttendance = async () => {
        try {
            if (!selectedClass || typeof selectedClass !== 'number') {
                showToast('warning', 'Vui lòng chọn lớp trước khi lưu điểm danh');
                return;
            }

            const records = Object.values(attendanceData).map(record => ({
                studentId: record.studentId,
                // For QR-scanned records, always send PRESENT and let the backend derive
                // LATE/PRESENT from checkInTime against its own (always current) config —
                // the client's lateThresholdMinutes is only a preview and can be stale if
                // the config changed after this tab was loaded (see loadAttendanceConfig).
                // Manual status overrides (checkbox/dropdown, no QR scan involved) are sent as-is.
                status: !record.present
                    ? (record.status === 'EXCUSED' ? 'EXCUSED' as const : 'ABSENT' as const)
                    : record.isQrScanned
                        ? 'PRESENT' as const
                        : (record.status === 'LATE' ? 'LATE' as const : 'PRESENT' as const),
                notes: record.notes,
                attendanceDate: selectedDate,
                // Only forward checkInTime for real QR scans — the server uses it to refresh
                // the persisted check-in time (and recalculate status) on re-scan.
                checkInTime: record.isQrScanned && record.checkInTime
                    ? `${selectedDate}T${record.checkInTime}:00`
                    : undefined,
            }));

            if (records.length === 0) {
                showToast('warning', 'Không có học sinh nào để điểm danh');
                return;
            }

            await attendanceService.recordBatchAttendance(records);

            // Save class attendance summary
            const presentCount = filteredStudents.filter(s => attendanceData[s.id]?.present).length;
            const lateCount = filteredStudents.filter(s => attendanceData[s.id]?.present && attendanceData[s.id]?.status === 'LATE').length;
            const excusedCount = filteredStudents.filter(s => !attendanceData[s.id]?.present && attendanceData[s.id]?.status === 'EXCUSED').length;
            const absentCount = filteredStudents.filter(s => !attendanceData[s.id]?.present && attendanceData[s.id]?.status !== 'EXCUSED').length;

            await attendanceService.saveClassAttendanceSummary({
                classId: selectedClass,
                attendanceDate: selectedDate,
                totalStudents: filteredStudents.length,
                presentCount,
                lateCount,
                absentCount,
                excusedCount,
                notes: summaryNotes,
            });

            showToast('success', hasExistingAttendance
                ? `Đã cập nhật điểm danh cho ${records.length} học sinh`
                : `Đã lưu điểm danh cho ${records.length} học sinh`);
            // Clear pending QR scans — data is now in DB, let the reload rebuild state cleanly
            pendingRecords.current = {};
            loadAttendanceByDate();
            setSummaryNotes('');
        } catch (error: any) {
            showToast('error', error.response?.data?.message || 'Lỗi khi lưu điểm danh');
        }
    };

    // Format a Date to "HH:mm" for display (24 h, no AM/PM)
    const toDisplayTime = (d: Date): string => {
        return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
    };

    const handleQrScan = () => {
        if (!qrInput.trim()) {
            showToast('warning', 'Vui lòng nhập mã QR');
            return;
        }

        if (!selectedClass) {
            showToast('warning', 'Vui lòng chọn lớp trước khi quét QR');
            return;
        }

        // Look up student locally from already-loaded classStudents — no round-trip needed
        const student = classStudents.find(s => s.qrCode === qrInput.trim());
        if (!student) {
            showToast('error', 'Mã QR không hợp lệ hoặc học sinh không thuộc lớp này');
            setQrDetectedAt(null);
            setQrInput('');
            return;
        }

        const scanMoment = qrDetectedAt || new Date();
        const currentMinutes = scanMoment.getHours() * 60 + scanMoment.getMinutes();
        const attendanceStatus: 'LATE' | 'ON_TIME' = currentMinutes > lateThresholdMinutes ? 'LATE' : 'ON_TIME';

        // Determine scan type from local state — no DB query needed
        const existing = attendanceData[student.id];
        const scanType: 'new' | 'updated' | 'existing' =
            existing?.present ? 'existing' :
            existing?.isExisting ? 'updated' :
            'new';

        setScannedStudent({
            ...student,
            qrCode: student.qrCode || '',
            status: 'ACTIVE',
            attendanceStatus,
            checkInTime: toDisplayTime(scanMoment),
        });
        setQrScanType(scanType);
        setQrDetectedAt(null);
        setShowConfirmModal(true);
        setQrInput('');
    };

    const handleConfirmAttendance = () => {
        if (!scannedStudent) return;

        // Update local state immediately — no API call here; backend saves happen on "Lưu điểm danh".
        // Also register in pendingRecords so silentRefresh does not overwrite this entry.
        if (scannedStudent.id) {
            setAttendanceData(prev => {
                const updated: AttendanceRecord = {
                    ...prev[scannedStudent.id],
                    present: true,
                    status: scannedStudent.attendanceStatus || 'ON_TIME',
                    checkInTime: scannedStudent.checkInTime,
                    isQrScanned: true,
                };
                pendingRecords.current[scannedStudent.id] = updated;
                return { ...prev, [scannedStudent.id]: updated };
            });
        }

        showToast('success', `Điểm danh thành công: ${scannedStudent.christianName || ''} ${scannedStudent.fullName}`);
        setShowConfirmModal(false);
        setScannedStudent(null);
        setQrScanType('new');
    };

    const handleRejectAttendance = () => {
        showToast('info', 'Đã từ chối điểm danh');
        setShowConfirmModal(false);
        setScannedStudent(null);
        setQrScanType('new');
        setQrDetectedAt(null);
    };

    const startQrScanner = async () => {
        // Refresh the late-threshold config every time the scanner opens — it may have
        // changed since this tab was loaded (e.g. an admin updating it from another device).
        loadAttendanceConfig();
        try {
            const stream = await navigator.mediaDevices.getUserMedia({video: {facingMode: 'environment'}});
            if (videoRef.current) {
                videoRef.current.srcObject = stream;
                videoRef.current.play();
                setShowQrScanner(true);
                scanQrCode();
            }
        } catch (error) {
            showToast('error', 'Không thể truy cập camera');
        }
    };

    const stopQrScanner = () => {
        if (videoRef.current && videoRef.current.srcObject) {
            const tracks = (videoRef.current.srcObject as MediaStream).getTracks();
            tracks.forEach(track => track.stop());
            videoRef.current.srcObject = null;
        }
        setShowQrScanner(false);
    };

    const scanQrCode = () => {
        if (!showQrScanner || !videoRef.current || !canvasRef.current) return;

        const canvas = canvasRef.current;
        const context = canvas.getContext('2d', {willReadFrequently: true});
        const video = videoRef.current;

        if (video.readyState === video.HAVE_ENOUGH_DATA && context) {
            canvas.width = video.videoWidth;
            canvas.height = video.videoHeight;
            context.drawImage(video, 0, 0, canvas.width, canvas.height);

            // Get image data and try to decode QR
            const imageData = context.getImageData(0, 0, canvas.width, canvas.height);
            const code = jsQR(imageData.data, imageData.width, imageData.height, {
                inversionAttempts: 'attemptBoth',
            });

            if (code) {
                // QR Code detected — capture detection time BEFORE the GLV presses Xác nhận
                setQrDetectedAt(new Date());
                setQrInput(code.data);
                showToast('success', 'Đã quét mã QR: ' + code.data.substring(0, 20) + '...');
                // Optionally auto-submit
                // handleQrScan();
            }
        }

        if (showQrScanner) {
            requestAnimationFrame(scanQrCode);
        }
    };

    const getStatusIcon = (status: AttendanceStatus) => {
        switch (status) {
            case 'PRESENT':
                return <CheckCircle className="w-5 h-5 text-green-600"/>;
            case 'ABSENT':
                return <XCircle className="w-5 h-5 text-red-600"/>;
            case 'LATE':
                return <Clock className="w-5 h-5 text-yellow-600"/>;
            case 'EXCUSED':
                return <AlertCircle className="w-5 h-5 text-blue-600"/>;
        }
    };

    const getAttendanceStatusColor = (present: boolean, status: string) => {
        if (status === 'EXCUSED') return 'bg-blue-50 text-blue-700 border-blue-200';
        if (!present) return 'bg-red-50 text-red-700 border-red-200';
        if (status === 'LATE') return 'bg-yellow-50 text-yellow-700 border-yellow-200';
        return 'bg-green-50 text-green-700 border-green-200';
    };

    const getStatusLabel = (status: AttendanceStatus) => {
        const labels: Record<AttendanceStatus, string> = {
            PRESENT: 'Có mặt',
            ABSENT: 'Vắng mặt',
            LATE: 'Đi muộn',
            EXCUSED: 'Có phép',
        };
        return labels[status];
    };

    const getStatusColor = (status: AttendanceStatus) => {
        const colors: Record<AttendanceStatus, string> = {
            PRESENT: 'bg-green-100 text-green-800',
            ABSENT: 'bg-red-100 text-red-800',
            LATE: 'bg-yellow-100 text-yellow-800',
            EXCUSED: 'bg-blue-100 text-blue-800',
        };
        return colors[status];
    };

    const hasExistingAttendance = classStudents.length > 0 &&
        classStudents.some(s => attendances.some(a => a.student.id === s.id));

    return (
        <div className="p-3 sm:p-6">
            {/* Class Attendance Section */}
            <Card className="mb-6">
                <CardHeader>
                    <CardTitle className="flex items-center gap-2">
                        <Users className="w-5 h-5"/>
                        Điểm Danh Theo Lớp
                    </CardTitle>
                </CardHeader>
                <CardContent>
                    {/* Controls */}
                    <div className="flex flex-col sm:flex-row gap-4 mb-6 sm:flex-wrap sm:items-end">
                        <div className="w-full sm:w-auto">
                            <label className="block text-sm font-medium text-gray-700 mb-1">Chọn lớp</label>
                            <select
                                value={selectedClass}
                                onChange={(e) => setSelectedClass(e.target.value ? parseInt(e.target.value) : '')}
                                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 sm:min-w-[200px]"
                            >
                                <option value="">-- Chọn lớp --</option>
                                {classes.map((cls) => (
                                    <option key={cls.id} value={cls.id}>
                                        {cls.className} - {cls.academicYear}
                                    </option>
                                ))}
                            </select>
                        </div>
                        <div className="w-full sm:w-auto">
                            <label className="block text-sm font-medium text-gray-700 mb-1">Ngày học</label>
                            <Input
                                type="date"
                                value={selectedDate}
                                onChange={(e) => setSelectedDate(e.target.value)}
                                className="w-full sm:w-48"
                            />
                        </div>
                        {selectedClass && (
                            <div className="w-full sm:w-auto">
                                <label className="block text-sm font-medium text-gray-700 mb-1">Tìm kiếm</label>
                                <Input
                                    type="text"
                                    value={searchTerm}
                                    onChange={(e) => setSearchTerm(e.target.value)}
                                    placeholder="Tên hoặc mã học sinh"
                                    className="w-full sm:w-64"
                                />
                            </div>
                        )}
                        {!isUser && selectedClass && (
                            <div className="w-full sm:w-auto">
                                <label className="block text-sm font-medium text-gray-700 mb-1">Ghi chú tổng hợp</label>
                                <Input
                                    type="text"
                                    value={summaryNotes}
                                    onChange={(e) => setSummaryNotes(e.target.value)}
                                    placeholder="Ghi chú cho buổi điểm danh..."
                                    className="w-full sm:w-64"
                                />
                            </div>
                        )}
                        {!isUser && selectedClass && (
                            <div className="flex gap-2 w-full sm:w-auto">
                                <Button onClick={() => setShowQrScanner(true)} variant="outline" className="flex-1 sm:flex-none">
                                    <Camera className="w-4 h-4 mr-2"/>
                                    Quét mã QR
                                </Button>
                                <Button onClick={handleSaveBatchAttendance} variant="primary" className="flex-1 sm:flex-none">
                                    <Save className="w-4 h-4 mr-2"/>
                                    {hasExistingAttendance ? 'Cập nhật' : 'Lưu điểm danh'}
                                </Button>
                            </div>
                        )}
                    </div>

                    {/* Attendance Table */}
                    {selectedClass ? (
                        isLoading ? (
                            <div className="text-center py-8">Đang tải...</div>
                        ) : classStudents.length > 0 ? (
                            <div>
                                {/* Warning for students still absent today, past the late-threshold buffer */}
                                {(() => {
                                    // Only relevant for the actual current day — reviewing a past
                                    // date shouldn't show a "still absent" live warning.
                                    const today = toLocalDateString(new Date());
                                    if (selectedDate !== today) return null;

                                    // Don't warn before attendance has even started for the class.
                                    if (!hasExistingAttendance) return null;

                                    // Give a 10-minute buffer past the configured late threshold
                                    // (default 07:40 → warn from 07:50) before flagging anyone,
                                    // so students who are merely running LATE aren't shown yet.
                                    const now = new Date();
                                    const nowMinutes = now.getHours() * 60 + now.getMinutes();
                                    const warnAfterMinutes = lateThresholdMinutes + 10;
                                    if (nowMinutes <= warnAfterMinutes) return null;

                                    const absentToday = filteredStudents
                                        .map(student => ({
                                            student,
                                            existingAttendance: attendances.find(a => a.student.id === student.id),
                                        }))
                                        // "Absent" = no check-in recorded at all, or explicitly marked ABSENT.
                                        // PRESENT / LATE / EXCUSED are not warnings.
                                        .filter(({existingAttendance}) => !existingAttendance || existingAttendance.status === 'ABSENT');

                                    if (absentToday.length === 0) return null;

                                    return (
                                        <div className="mb-4 p-4 bg-red-50 border border-red-200 rounded-lg">
                                            <div className="flex items-center gap-2 mb-2">
                                                <AlertCircle className="w-5 h-5 text-red-600"/>
                                                <span className="font-semibold text-red-700">Cảnh cáo học sinh đang vắng hôm nay ({absentToday.length}):</span>
                                            </div>
                                            <div className="space-y-1">
                                                {absentToday.map(({student, existingAttendance}) => (
                                                    <div key={student.id} className="text-sm text-red-600">
                                                        <span className="font-medium">{student.fullName}</span>
                                                        <span
                                                            className="text-gray-500"> ({student.studentCode})</span>
                                                        <span> - {existingAttendance ? 'Đã đánh dấu vắng' : 'Chưa điểm danh'}</span>
                                                    </div>
                                                ))}
                                            </div>
                                        </div>
                                    );
                                })()}

                                {/* Update notice banner */}
                                {hasExistingAttendance && !isUser && (
                                    <div className="mb-3 px-4 py-2 bg-amber-50 border border-amber-200 rounded-lg flex items-center gap-2 text-sm text-amber-700">
                                        <AlertCircle className="w-4 h-4 flex-shrink-0"/>
                                        Buổi này đã có dữ liệu điểm danh — lưu lại sẽ cập nhật các bản ghi hiện có
                                    </div>
                                )}

                                {/* Summary - Moved above table */}
                                <div className="mb-3 sm:mb-4 p-2.5 sm:p-4 bg-gray-50 rounded-lg flex flex-wrap gap-x-4 sm:gap-x-6 gap-y-1.5 sm:gap-y-2 text-xs sm:text-sm">
                  <span className="font-medium">
                    Tổng: {filteredStudents.length} học sinh {searchTerm && `(đã lọc từ ${classStudents.length})`}
                  </span>
                                    <span className="text-green-700">
                    Có mặt: {filteredStudents.filter(s => attendanceData[s.id]?.present).length}
                  </span>
                                    <span className="text-red-700">
                    Vắng: {filteredStudents.filter(s => !attendanceData[s.id]?.present).length}
                  </span>
                                    <span className="text-yellow-700">
                    Đi muộn: {filteredStudents.filter(s => attendanceData[s.id]?.present && attendanceData[s.id]?.status === 'LATE').length}
                  </span>
                                    <span className="text-blue-700">
                    Có phép: {filteredStudents.filter(s => !attendanceData[s.id]?.present && attendanceData[s.id]?.status === 'EXCUSED').length}
                  </span>
                                </div>

                                {/* Mobile: card list with big tap-friendly status buttons */}
                                <div className="md:hidden space-y-2">
                                    {filteredStudents.map((student, index) => {
                                        const record = attendanceData[student.id] || {
                                            present: false,
                                            status: 'ABSENT',
                                            notes: ''
                                        };
                                        const isExcused = !record.present && record.status === 'EXCUSED';
                                        const isAbsent = !record.present && !isExcused;

                                        return (
                                            <div
                                                key={student.id}
                                                className={`border rounded-lg p-3 shadow-sm ${
                                                    isAbsent ? 'bg-red-50 border-red-200' :
                                                    isExcused ? 'bg-blue-50 border-blue-200' :
                                                    record.isExisting ? 'bg-blue-50/40 border-blue-200' : 'bg-white'
                                                }`}
                                            >
                                                <div className="flex items-start justify-between gap-2">
                                                    <div>
                                                        <p className="font-semibold text-gray-900">{index + 1}. {student.fullName}</p>
                                                        {student.christianName && (
                                                            <p className="text-sm text-blue-700 font-medium">{student.christianName}</p>
                                                        )}
                                                        <p className="text-xs text-gray-500 font-mono">{student.studentCode}</p>
                                                    </div>
                                                    <span className="text-xs font-mono text-gray-500 whitespace-nowrap">
                                                        {record.checkInTime ? record.checkInTime : record.isExisting ? 'đã lưu' : ''}
                                                    </span>
                                                </div>
                                                <div className="mt-2 grid grid-cols-4 gap-2">
                                                    <button
                                                        type="button"
                                                        disabled={isUser}
                                                        onClick={() => setStudentStatus(student.id, 'ON_TIME')}
                                                        className={`min-h-[44px] rounded-lg text-sm font-medium border transition-colors ${
                                                            record.present && record.status === 'ON_TIME'
                                                                ? 'bg-green-600 text-white border-green-600'
                                                                : 'bg-white text-gray-700 border-gray-300'
                                                        } ${isUser ? 'opacity-50 cursor-not-allowed' : ''}`}
                                                    >
                                                        Có mặt
                                                    </button>
                                                    <button
                                                        type="button"
                                                        disabled={isUser}
                                                        onClick={() => setStudentStatus(student.id, 'LATE')}
                                                        className={`min-h-[44px] rounded-lg text-sm font-medium border transition-colors ${
                                                            record.present && record.status === 'LATE'
                                                                ? 'bg-yellow-500 text-white border-yellow-500'
                                                                : 'bg-white text-gray-700 border-gray-300'
                                                        } ${isUser ? 'opacity-50 cursor-not-allowed' : ''}`}
                                                    >
                                                        Đi muộn
                                                    </button>
                                                    <button
                                                        type="button"
                                                        disabled={isUser}
                                                        onClick={() => setStudentStatus(student.id, 'ABSENT')}
                                                        className={`min-h-[44px] rounded-lg text-sm font-medium border transition-colors ${
                                                            isAbsent
                                                                ? 'bg-red-600 text-white border-red-600'
                                                                : 'bg-white text-gray-700 border-gray-300'
                                                        } ${isUser ? 'opacity-50 cursor-not-allowed' : ''}`}
                                                    >
                                                        Vắng
                                                    </button>
                                                    <button
                                                        type="button"
                                                        disabled={isUser}
                                                        onClick={() => setStudentStatus(student.id, 'EXCUSED')}
                                                        className={`min-h-[44px] rounded-lg text-sm font-medium border transition-colors ${
                                                            isExcused
                                                                ? 'bg-blue-600 text-white border-blue-600'
                                                                : 'bg-white text-gray-700 border-gray-300'
                                                        } ${isUser ? 'opacity-50 cursor-not-allowed' : ''}`}
                                                    >
                                                        Có phép
                                                    </button>
                                                </div>
                                                <input
                                                    type="text"
                                                    value={record.notes}
                                                    onChange={(e) => handleAttendanceChange(student.id, 'notes', e.target.value)}
                                                    disabled={isUser}
                                                    placeholder="Ghi chú..."
                                                    className={`mt-2 w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 ${isUser ? 'bg-gray-100 cursor-not-allowed' : ''}`}
                                                />
                                            </div>
                                        );
                                    })}
                                </div>

                                {/* Desktop: table */}
                                <div className="hidden md:block overflow-x-auto">
                                    <table className="w-full border-collapse">
                                        <thead>
                                        <tr className="bg-gray-100 border-b-2 border-gray-200">
                                            <th className="text-left p-3 w-12">STT</th>
                                            <th className="text-left p-3">Mã HV</th>
                                            <th className="text-left p-3">Tên Thánh</th>
                                            <th className="text-left p-3">Họ và tên</th>
                                            <th className="text-center p-3 w-24">Có mặt</th>
                                            <th className="text-left p-3 w-32">Thời gian</th>
                                            <th className="text-left p-3 w-36">Trạng thái</th>
                                            <th className="text-left p-3">Ghi chú</th>
                                        </tr>
                                        </thead>
                                        <tbody>
                                        {filteredStudents.map((student, index) => {
                                            const record = attendanceData[student.id] || {
                                                present: false,
                                                status: 'ABSENT',
                                                notes: ''
                                            };
                                            const isExcused = !record.present && record.status === 'EXCUSED';
                                            const isAbsent = !record.present && !isExcused;

                                            return (
                                                <tr
                                                    key={student.id}
                                                    className={`border-b hover:bg-gray-50 transition-colors ${
                                                        isAbsent ? 'bg-red-50 opacity-75' :
                                                        isExcused ? 'bg-blue-50/40' :
                                                        record.isExisting ? 'bg-blue-50/30' : ''
                                                    }`}
                                                >
                                                    <td className="p-3 text-center font-medium">{index + 1}</td>
                                                    <td className="p-3 font-mono text-sm">{student.studentCode}</td>
                                                    <td className="p-3 font-medium text-blue-700">
                                                        {student.christianName || '-'}
                                                    </td>
                                                    <td className="p-3 font-medium">
                                                        {student.fullName}
                                                    </td>
                                                    <td className="p-3 text-center">
                                                        <input
                                                            type="checkbox"
                                                            checked={record.present}
                                                            onChange={(e) => handleAttendanceChange(student.id, 'present', e.target.checked)}
                                                            disabled={isUser}
                                                            className={`w-5 h-5 rounded border-gray-300 text-blue-600 focus:ring-blue-500 ${isUser ? 'cursor-not-allowed opacity-50' : 'cursor-pointer'}`}
                                                        />
                                                    </td>
                                                    <td className="p-3 text-sm font-mono">
                                                        {record.checkInTime
                                                            ? record.checkInTime
                                                            : record.isExisting
                                                                ? <span className="text-xs text-blue-500 font-sans">đã lưu</span>
                                                                : '-'
                                                        }
                                                    </td>
                                                    <td className="p-3">
                                                        <select
                                                            value={record.status}
                                                            onChange={(e) => setStudentStatus(student.id, e.target.value as 'ON_TIME' | 'LATE' | 'ABSENT' | 'EXCUSED')}
                                                            disabled={isUser}
                                                            className={`w-full px-2 py-1 text-sm rounded border ${
                                                                getAttendanceStatusColor(record.present, record.status)
                                                            } ${isUser ? 'opacity-50 cursor-not-allowed' : ''}`}
                                                        >
                                                            <option value="ON_TIME">Đúng giờ</option>
                                                            <option value="LATE">Đi muộn</option>
                                                            <option value="ABSENT">Vắng</option>
                                                            <option value="EXCUSED">Vắng có phép</option>
                                                        </select>
                                                    </td>
                                                    <td className="p-3">
                                                        <input
                                                            type="text"
                                                            value={record.notes}
                                                            onChange={(e) => handleAttendanceChange(student.id, 'notes', e.target.value)}
                                                            disabled={isUser}
                                                            placeholder="Ghi chú..."
                                                            className={`w-full px-2 py-1 text-sm border rounded focus:outline-none focus:ring-2 focus:ring-blue-500 ${isUser ? 'bg-gray-100 cursor-not-allowed' : ''}`}
                                                        />
                                                    </td>
                                                </tr>
                                            );
                                        })}
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                        ) : (
                            <div className="text-center py-8 text-gray-500">
                                Không có học sinh nào trong lớp này
                            </div>
                        )
                    ) : (
                        <div className="text-center py-8 text-gray-500">
                            Vui lòng chọn lớp để điểm danh
                        </div>
                    )}
                </CardContent>
            </Card>

            {!isUser && (
                <Modal
                    isOpen={showModal}
                    onClose={() => setShowModal(false)}
                    title="Điểm danh thủ công"
                >
                    <ManualAttendanceForm
                        students={students}
                        onRecord={handleRecordAttendance}
                        onCancel={() => setShowModal(false)}
                    />
                </Modal>
            )}

            {/* QR Camera Scanner Modal */}
            {!isUser && (
                <Modal
                    isOpen={showQrScanner}
                    onClose={() => {
                        stopQrScanner();
                        setShowQrScanner(false);
                    }}
                    title="Quét mã QR"
                    size="lg"
                >
                    <div className="space-y-4">
                        <div className="relative bg-black rounded-lg overflow-hidden" style={{minHeight: '300px'}}>
                            <video
                                ref={videoRef}
                                autoPlay
                                playsInline
                                muted
                                className="w-full h-auto"
                                style={{maxHeight: '400px'}}
                            />
                            <canvas ref={canvasRef} className="hidden"/>

                            {/* Scan overlay */}
                            <div className="absolute inset-0 flex items-center justify-center pointer-events-none">
                                <div className="w-48 h-48 border-2 border-white rounded-lg opacity-50">
                                    <div
                                        className="absolute top-0 left-0 w-4 h-4 border-t-4 border-l-4 border-blue-500 -mt-1 -ml-1"></div>
                                    <div
                                        className="absolute top-0 right-0 w-4 h-4 border-t-4 border-r-4 border-blue-500 -mt-1 -mr-1"></div>
                                    <div
                                        className="absolute bottom-0 left-0 w-4 h-4 border-b-4 border-l-4 border-blue-500 -mb-1 -ml-1"></div>
                                    <div
                                        className="absolute bottom-0 right-0 w-4 h-4 border-b-4 border-r-4 border-blue-500 -mb-1 -mr-1"></div>
                                </div>
                            </div>
                        </div>

                        <div className="flex gap-2 justify-center">
                            <Input
                                value={qrInput}
                                onChange={(e) => { setQrInput(e.target.value); setQrDetectedAt(null); }}
                                placeholder="Nhập mã QR thủ công nếu cần"
                                className="flex-1"
                            />
                            <Button onClick={handleQrScan}>
                                <QrCode className="w-4 h-4 mr-2"/>
                                Xác nhận
                            </Button>
                        </div>

                        <p className="text-sm text-gray-500 text-center">
                            Đưa mã QR vào khung hình để quét tự động hoặc nhập thủ công
                        </p>
                    </div>
                </Modal>
            )}

            {/* Confirmation Modal for QR Scan */}
            {!isUser && scannedStudent && (
                <Modal
                    isOpen={showConfirmModal}
                    onClose={() => {
                        setShowConfirmModal(false);
                        setScannedStudent(null);
                        setQrScanType('new');
                    }}
                    title="Xác Nhận Điểm Danh"
                    size="md"
                >
                    <div className="space-y-4">
                        {qrScanType === 'updated' && (
                            <div className="px-3 py-2 bg-amber-50 border border-amber-200 rounded-lg text-sm text-amber-700 flex items-center gap-2">
                                <AlertCircle className="w-4 h-4 flex-shrink-0"/>
                                Học viên vừa được cập nhật từ vắng → có mặt
                            </div>
                        )}
                        {qrScanType === 'existing' && (
                            <div className="px-3 py-2 bg-blue-50 border border-blue-200 rounded-lg text-sm text-blue-700 flex items-center gap-2">
                                <CheckCircle className="w-4 h-4 flex-shrink-0"/>
                                Học viên đã điểm danh rồi — xác nhận sẽ cập nhật thời gian theo lần quét mới nhất
                            </div>
                        )}
                        <div className="bg-blue-50 p-4 rounded-lg">
                            <h3 className="font-semibold text-lg mb-3">Thông tin học viên</h3>
                            <div className="space-y-2">
                                <div className="flex justify-between">
                                    <span className="text-gray-600">Mã HV:</span>
                                    <span className="font-medium">{scannedStudent.studentCode}</span>
                                </div>
                                <div className="flex justify-between">
                                    <span className="text-gray-600">Tên Thánh:</span>
                                    <span className="font-medium">{scannedStudent.christianName || '-'}</span>
                                </div>
                                <div className="flex justify-between">
                                    <span className="text-gray-600">Họ và tên:</span>
                                    <span className="font-medium">{scannedStudent.fullName}</span>
                                </div>
                                <div className="flex justify-between">
                                    <span className="text-gray-600">Ngày sinh:</span>
                                    <span className="font-medium">{scannedStudent.dateOfBirth || '-'}</span>
                                </div>
                                <div className="flex justify-between">
                                    <span className="text-gray-600">
                                        {qrScanType === 'existing' ? 'Thời gian quét mới:' : qrScanType === 'updated' ? 'Thời gian điểm danh mới:' : 'Thời gian quét:'}
                                    </span>
                                    <span
                                        className="font-medium text-green-600">{scannedStudent.checkInTime}</span>
                                </div>
                                <div className="flex justify-between">
                                    <span className="text-gray-600">Trạng thái:</span>
                                    <span className={`font-medium ${
                                        scannedStudent.attendanceStatus === 'LATE' ? 'text-yellow-600' : 'text-green-600'
                                    }`}>
                                        {scannedStudent.attendanceStatus === 'LATE' ? '⚠️ Đi muộn' : '✅ Đúng giờ'}
                                    </span>
                                </div>
                            </div>
                        </div>

                        <div className="flex gap-3 justify-end">
                            <Button onClick={handleRejectAttendance} variant="outline">
                                <XCircle className="w-4 h-4 mr-2"/>
                                Từ chối
                            </Button>
                            <Button onClick={handleConfirmAttendance} variant="primary">
                                <CheckCircle className="w-4 h-4 mr-2"/>
                                Xác nhận điểm danh
                            </Button>
                        </div>
                    </div>
                </Modal>
            )}
        </div>
    );
};

const ManualAttendanceForm: React.FC<{
    students: Student[];
    onRecord: (studentId: number, status: AttendanceStatus, notes?: string) => void;
    onCancel: () => void;
}> = ({students, onRecord, onCancel}) => {
    const [selectedStudentId, setSelectedStudentId] = useState<number>(0);
    const [status, setStatus] = useState<AttendanceStatus>('PRESENT');
    const [notes, setNotes] = useState('');

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault();
        if (selectedStudentId === 0) {
            return;
        }
        onRecord(selectedStudentId, status, notes);
        setSelectedStudentId(0);
        setStatus('PRESENT');
        setNotes('');
    };

    return (
        <form onSubmit={handleSubmit} className="space-y-4">
            <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Học sinh</label>
                <select
                    value={selectedStudentId}
                    onChange={(e) => setSelectedStudentId(parseInt(e.target.value))}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                    required
                >
                    <option value={0}>Chọn học sinh</option>
                    {students.map((student) => (
                        <option key={student.id} value={student.id}>
                            {student.studentCode} - {student.christianName ? `${student.christianName} - ` : ''}{student.fullName}
                        </option>
                    ))}
                </select>
            </div>
            <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Trạng thái</label>
                <select
                    value={status}
                    onChange={(e) => setStatus(e.target.value as AttendanceStatus)}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                    required
                >
                    <option value="PRESENT">Có mặt</option>
                    <option value="ABSENT">Vắng mặt</option>
                    <option value="LATE">Đi muộn</option>
                    <option value="EXCUSED">Có phép</option>
                </select>
            </div>
            <Input
                label="Ghi chú"
                value={notes}
                onChange={(e) => setNotes(e.target.value)}
                placeholder="Ghi chú (tùy chọn)"
            />
            <div className="flex gap-2 justify-end">
                <Button type="button" variant="outline" onClick={onCancel}>
                    Hủy
                </Button>
                <Button type="submit">Điểm danh</Button>
            </div>
        </form>
    );
};







