import React, { useState, useEffect } from 'react';
import { Container, Button, Table, Modal, Form, Alert } from 'react-bootstrap';
import type { CustomerResponse } from '../services/api';
import { customerApi } from '../services/api';
import TransactionHistoryModal from './TransactionHistoryModal';

const CustomerManagement: React.FC = () => {
    const [customers, setCustomers] = useState<CustomerResponse[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    // Modal states
    const [showAdd, setShowAdd] = useState(false);
    const [showDeposit, setShowDeposit] = useState(false);
    const [selectedCustomer, setSelectedCustomer] = useState<CustomerResponse | null>(null);

    // Form states
    const [newCustomer, setNewCustomer] = useState({ name: '', phone: '', address: '' });
    const [depositAmount, setDepositAmount] = useState<number>(0);
    const [validErrors, setValidErrors] = useState<any>({});

    // Transaction History Modal
    const [showHistory, setShowHistory] = useState(false);
    const [historyCustomer, setHistoryCustomer] = useState<CustomerResponse | null>(null);

    const fetchCustomers = async () => {
        try {
            setLoading(true);
            const response = await customerApi.getAll();
            setCustomers(response.data);
            setError(null);
        } catch (err) {
            setError('Không thể tải danh sách khách hàng');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchCustomers();
    }, []);

    const handleAddCustomer = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            await customerApi.create(newCustomer);
            setShowAdd(false);
            setNewCustomer({ name: '', phone: '', address: '' });
            setValidErrors({});
            fetchCustomers();
        } catch (err: any) {
            if (err.response?.data?.errors) {
                setValidErrors(err.response.data.errors);
            } else {
                setError(err.response?.data?.message || 'Có lỗi xảy ra khi thêm khách hàng');
            }
        }
    };

    const handleDeposit = async (e: React.FormEvent) => {
        e.preventDefault();
        if (!selectedCustomer) return;
        try {
            await customerApi.deposit(selectedCustomer.id, depositAmount);
            setShowDeposit(false);
            setDepositAmount(0);
            fetchCustomers();
        } catch (err: any) {
            setError(err.response?.data?.message || 'Có lỗi xảy ra khi nạp tiền');
        }
    };

    return (
        <Container className="mt-4">
            <div className="d-flex justify-content-between align-items-center mb-4">
                <h2 className="text-primary fw-bold">Quản lý Khách hàng</h2>
                <Button variant="primary" onClick={() => setShowAdd(true)}>
                    <i className="bi bi-person-plus-fill me-2"></i> Thêm khách hàng
                </Button>
            </div>

            {error && <Alert variant="danger" onClose={() => setError(null)} dismissible>{error}</Alert>}

            <div className="card shadow-sm border-0">
                <div className="card-body p-0">
                    <Table responsive hover className="mb-0">
                        <thead className="table-light">
                            <tr>
                                <th>#</th>
                                <th>Họ tên</th>
                                <th>Số điện thoại</th>
                                <th>Địa chỉ</th>
                                <th className="text-end">Số dư Tiền ứng (VNĐ)</th>
                                <th className="text-center">Hành động</th>
                            </tr>
                        </thead>
                        <tbody>
                            {loading ? (
                                <tr><td colSpan={6} className="text-center py-4">Đang tải...</td></tr>
                            ) : customers.length === 0 ? (
                                <tr><td colSpan={6} className="text-center py-4 text-muted">Chưa có khách hàng nào</td></tr>
                            ) : (
                                customers.map((c, index) => (
                                    <tr key={c.id}>
                                        <td>{index + 1}</td>
                                        <td className="fw-medium">{c.name}</td>
                                        <td>{c.phone}</td>
                                        <td>{c.address}</td>
                                        <td className="text-end text-success fw-bold">
                                            {c.creditBalance.toLocaleString('vi-VN')}
                                        </td>
                                        <td className="text-center">
                                            <div className="d-flex gap-1 justify-content-center">
                                                <Button 
                                                    variant="outline-success" 
                                                    size="sm"
                                                    onClick={() => {
                                                        setSelectedCustomer(c);
                                                        setShowDeposit(true);
                                                    }}
                                                >
                                                    💰 Nạp tiền
                                                </Button>
                                                <Button
                                                    variant="outline-info"
                                                    size="sm"
                                                    onClick={() => {
                                                        setHistoryCustomer(c);
                                                        setShowHistory(true);
                                                    }}
                                                >
                                                    📋 Lịch sử
                                                </Button>
                                            </div>
                                        </td>
                                    </tr>
                                ))
                            )}
                        </tbody>
                    </Table>
                </div>
            </div>

            {/* Modal Add Customer */}
            <Modal show={showAdd} onHide={() => setShowAdd(false)} centered>
                <Modal.Header closeButton>
                    <Modal.Title>Thêm khách hàng mới</Modal.Title>
                </Modal.Header>
                <Form onSubmit={handleAddCustomer}>
                    <Modal.Body>
                        <Form.Group className="mb-3">
                            <Form.Label>Tên khách hàng <span className="text-danger">*</span></Form.Label>
                            <Form.Control 
                                type="text" 
                                placeholder="Nhập họ tên" 
                                required 
                                value={newCustomer.name}
                                isInvalid={!!validErrors.name}
                                onChange={e => setNewCustomer({...newCustomer, name: e.target.value})}
                            />
                            <Form.Control.Feedback type="invalid">{validErrors.name}</Form.Control.Feedback>
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Số điện thoại <span className="text-danger">*</span></Form.Label>
                            <Form.Control 
                                type="text" 
                                placeholder="Nhập SĐT" 
                                required 
                                value={newCustomer.phone}
                                isInvalid={!!validErrors.phone}
                                onChange={e => setNewCustomer({...newCustomer, phone: e.target.value})}
                            />
                            <Form.Control.Feedback type="invalid">{validErrors.phone}</Form.Control.Feedback>
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Địa chỉ</Form.Label>
                            <Form.Control 
                                as="textarea" 
                                rows={2} 
                                placeholder="Nhập địa chỉ" 
                                value={newCustomer.address}
                                onChange={e => setNewCustomer({...newCustomer, address: e.target.value})}
                            />
                        </Form.Group>
                    </Modal.Body>
                    <Modal.Footer>
                        <Button variant="secondary" onClick={() => setShowAdd(false)}>Hủy</Button>
                        <Button variant="primary" type="submit">Lưu lại</Button>
                    </Modal.Footer>
                </Form>
            </Modal>

            {/* Modal Deposit */}
            <Modal show={showDeposit} onHide={() => setShowDeposit(false)} centered>
                <Modal.Header closeButton>
                    <Modal.Title>Nạp tiền ứng</Modal.Title>
                </Modal.Header>
                <Form onSubmit={handleDeposit}>
                    <Modal.Body>
                        <div className="mb-3 p-3 bg-light rounded">
                            <div className="small text-muted mb-1">Khách hàng:</div>
                            <div className="fw-bold">{selectedCustomer?.name} - {selectedCustomer?.phone}</div>
                        </div>
                        <Form.Group className="mb-3">
                            <Form.Label>Số tiền nạp (VNĐ) <span className="text-danger">*</span></Form.Label>
                            <Form.Control 
                                type="number" 
                                min="1000"
                                step="1000"
                                required 
                                value={depositAmount}
                                onChange={e => setDepositAmount(Number(e.target.value))}
                            />
                            <Form.Text className="text-muted">Tối thiểu 1,000 VNĐ</Form.Text>
                        </Form.Group>
                    </Modal.Body>
                    <Modal.Footer>
                        <Button variant="secondary" onClick={() => setShowDeposit(false)}>Hủy</Button>
                        <Button variant="success" type="submit">Xác nhận nạp</Button>
                    </Modal.Footer>
                </Form>
            </Modal>
            {/* Modal Transaction History */}
            <TransactionHistoryModal
                show={showHistory}
                customer={historyCustomer}
                onHide={() => setShowHistory(false)}
            />
        </Container>
    );
};

export default CustomerManagement;
